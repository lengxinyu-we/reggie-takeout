package com.itheima.reggie.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.itheima.reggie.common.EmployeePasswordPolicy;
import com.itheima.reggie.common.Result;
import com.itheima.reggie.common.ResultCode;
import com.itheima.reggie.common.exception.BusinessException;
import com.itheima.reggie.entity.Employee;
import com.itheima.reggie.service.EmployeeService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.DigestUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * 员工管理：所有接口统一返回 Result，状态码取自 ResultCode
 */
@Slf4j
@RestController
@RequestMapping("/employee")
public class EmployeeController {

    /** 15 分钟内连续失败达到该次数即锁定 */
    public static final int MAX_FAIL_COUNT = 5;
    /** 统计失败次数的时间窗口：15 分钟 */
    public static final int FAIL_WINDOW_MINUTES = 15;
    /** 锁定时长：15 分钟 */
    public static final int LOCK_MINUTES = 15;

    @Autowired
    private EmployeeService employeeService;

    /**
     * 员工登录（统一响应版本）
     * 用户名或密码为空 —— 抛出 BusinessException，由全局异常处理器返回 code 400
     * 用户名不存在、密码错误 —— 返回 code 401
     * 账号锁定 —— 返回 code 423
     * 登录成功 —— 返回 code 200 和员工信息
     */
    @PostMapping("/login")
    public Result<Employee> login(HttpServletRequest request, @RequestBody Employee employee) {
        String username = employee.getUsername();
        String password = employee.getPassword();

        // 0、参数校验：为空直接抛业务异常，交给 GlobalExceptionHandler 统一处理
        if (!StringUtils.hasText(username) || !StringUtils.hasText(password)) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "用户名和密码不能为空");
        }

        // 1、将页面提交的密码进行 MD5 加密处理
        String md5Password = DigestUtils.md5DigestAsHex(password.getBytes());

        // 2、根据用户名查询数据库
        LambdaQueryWrapper<Employee> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Employee::getUsername, username);
        Employee emp = employeeService.getOne(queryWrapper);
        if (emp == null) {
            log.info("登录失败：用户名 {} 不存在", username);
            return Result.error(ResultCode.UNAUTHORIZED, "用户名或密码错误");
        }

        LocalDateTime now = LocalDateTime.now();

        // 3、账号仍在锁定期内，直接拒绝
        if (emp.getLockUntil() != null && emp.getLockUntil().isAfter(now)) {
            long seconds = Duration.between(now, emp.getLockUntil()).getSeconds();
            long minutes = (seconds + 59) / 60;
            log.info("登录失败：账号 {} 处于锁定期，剩余 {} 秒", emp.getUsername(), seconds);
            return Result.error(ResultCode.LOCKED, "账号已锁定，请 " + minutes + " 分钟后再试");
        }

        // 4、密码不一致，累计失败次数
        if (!emp.getPassword().equals(md5Password)) {
            return handleLoginFailure(emp, now);
        }

        // 5、账号被禁用
        if (emp.getStatus() != null && emp.getStatus() == 0) {
            log.info("登录失败：账号 {} 已被禁用", emp.getUsername());
            return Result.error(ResultCode.FORBIDDEN, "账号已被禁用");
        }

        // 6、登录成功：清零失败计数与锁定信息，把员工 id 存入 Session
        clearFailure(emp.getId());
        request.getSession().setAttribute("employee", emp.getId());
        log.info("登录成功：员工 {}，sessionId={}", emp.getName(), request.getSession().getId());

        // 7、只把登录后前端真正需要的字段放进 data，身份证号、手机号等不下发
        Employee loginUser = new Employee();
        loginUser.setId(emp.getId());
        loginUser.setName(emp.getName());
        loginUser.setUsername(emp.getUsername());
        loginUser.setStatus(emp.getStatus());
        return Result.success(loginUser);
    }

    /**
     * 密码错误时累计失败次数：从本轮首次失败开始计时，
     * 15 分钟内满 5 次就锁定 15 分钟，锁定信息与计数都写回数据库。
     */
    private Result<Employee> handleLoginFailure(Employee emp, LocalDateTime now) {
        boolean newRound = emp.getFirstFailTime() == null
                || now.isAfter(emp.getFirstFailTime().plusMinutes(FAIL_WINDOW_MINUTES));
        int count = newRound ? 1 : (emp.getFailCount() == null ? 0 : emp.getFailCount()) + 1;
        LocalDateTime firstFailTime = newRound ? now : emp.getFirstFailTime();

        LambdaUpdateWrapper<Employee> update = new LambdaUpdateWrapper<Employee>()
                .eq(Employee::getId, emp.getId())
                .set(Employee::getFailCount, count)
                .set(Employee::getFirstFailTime, firstFailTime);

        if (count >= MAX_FAIL_COUNT) {
            LocalDateTime lockUntil = now.plusMinutes(LOCK_MINUTES);
            update.set(Employee::getLockUntil, lockUntil);
            employeeService.update(update);
            log.info("账号 {} 连续失败 {} 次，锁定至 {}", emp.getUsername(), count, lockUntil);
            return Result.error(ResultCode.LOCKED,
                    "密码连续错误 " + MAX_FAIL_COUNT + " 次，账号已锁定 " + LOCK_MINUTES + " 分钟");
        }

        employeeService.update(update);
        log.info("账号 {} 登录失败，第 {} 次", emp.getUsername(), count);
        return Result.error(ResultCode.UNAUTHORIZED, "用户名或密码错误，还可尝试 " + (MAX_FAIL_COUNT - count) + " 次");
    }

    /**
     * 登录成功后清零失败计数、首次失败时间和锁定截止时间
     */
    private void clearFailure(Long employeeId) {
        employeeService.update(new LambdaUpdateWrapper<Employee>()
                .eq(Employee::getId, employeeId)
                .set(Employee::getFailCount, 0)
                .set(Employee::getFirstFailTime, null)
                .set(Employee::getLockUntil, null));
    }

    /**
     * 修改员工密码：新密码必须通过密码复杂性策略校验
     */
    @PostMapping("/updatePassword")
    public Result<String> updatePassword(HttpServletRequest request, @RequestBody Map<String, String> map) {
        Long employeeId = (Long) request.getSession().getAttribute("employee");
        if (employeeId == null) {
            return Result.error(ResultCode.UNAUTHORIZED, "请先登录");
        }
        String oldPassword = map.get("oldPassword");
        String newPassword = map.get("newPassword");
        if (!StringUtils.hasText(oldPassword) || !StringUtils.hasText(newPassword)) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "原密码和新密码不能为空");
        }

        Employee emp = employeeService.getById(employeeId);
        if (emp == null) {
            return Result.error(ResultCode.UNAUTHORIZED, "员工不存在");
        }
        if (!emp.getPassword().equals(DigestUtils.md5DigestAsHex(oldPassword.getBytes()))) {
            return Result.error(ResultCode.UNAUTHORIZED, "原密码不正确");
        }
        String message = EmployeePasswordPolicy.check(newPassword);
        if (message != null) {
            log.info("修改密码失败：{}", message);
            return Result.error(ResultCode.PARAM_ERROR, message);
        }
        emp.setPassword(DigestUtils.md5DigestAsHex(newPassword.getBytes()));
        employeeService.updateById(emp);
        log.info("员工 {} 密码修改成功", emp.getUsername());
        return Result.success("密码修改成功");
    }

    /**
     * 员工退出
     */
    @PostMapping("/logout")
    public Result<String> logout(HttpServletRequest request) {
        request.getSession().removeAttribute("employee");
        return Result.success("退出成功");
    }
}

package com.itheima.reggie.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.itheima.reggie.common.EmployeePasswordPolicy;
import com.itheima.reggie.common.R;
import com.itheima.reggie.entity.Employee;
import com.itheima.reggie.service.EmployeeService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.DigestUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * 员工管理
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
     * 员工登录
     * 1. 将页面提交的密码进行 MD5 加密
     * 2. 根据用户名查询员工
     * 3. 先判断账号是否处于锁定期，锁定期间即使密码正确也不允许登录
     * 4. 密码错误则累计失败次数，15 分钟内满 5 次锁定 15 分钟
     * 5. 登录成功后清零失败记录，并把员工 id 存入 Session
     */
    @PostMapping("/login")
    public R<Employee> login(HttpServletRequest request, @RequestBody Employee employee) {
        // 1、将页面提交的密码进行 MD5 加密处理
        String password = DigestUtils.md5DigestAsHex(employee.getPassword().getBytes());

        // 2、根据用户名查询数据库
        LambdaQueryWrapper<Employee> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Employee::getUsername, employee.getUsername());
        Employee emp = employeeService.getOne(queryWrapper);
        if (emp == null) {
            log.info("登录失败：用户名 {} 不存在", employee.getUsername());
            return R.error("用户名或密码错误");
        }

        LocalDateTime now = LocalDateTime.now();

        // 3、账号仍在锁定期内，直接拒绝
        if (emp.getLockUntil() != null && emp.getLockUntil().isAfter(now)) {
            long seconds = Duration.between(now, emp.getLockUntil()).getSeconds();
            long minutes = (seconds + 59) / 60;
            log.info("登录失败：账号 {} 处于锁定期，剩余 {} 秒", emp.getUsername(), seconds);
            return R.error("账号已锁定，请 " + minutes + " 分钟后再试");
        }

        // 4、密码不一致，累计失败次数
        if (!emp.getPassword().equals(password)) {
            return handleLoginFailure(emp, now);
        }

        // 5、账号被禁用
        if (emp.getStatus() != null && emp.getStatus() == 0) {
            log.info("登录失败：账号 {} 已被禁用", emp.getUsername());
            return R.error("账号已被禁用");
        }

        // 6、登录成功：清零失败计数与锁定信息，把员工 id 存入 Session
        clearFailure(emp.getId());
        request.getSession().setAttribute("employee", emp.getId());
        emp.setFailCount(0);
        emp.setFirstFailTime(null);
        emp.setLockUntil(null);
        log.info("登录成功：员工 {}，sessionId={}", emp.getName(), request.getSession().getId());
        return R.success(emp);
    }

    /**
     * 密码错误时累计失败次数：从本轮首次失败开始计时，
     * 15 分钟内满 5 次就锁定 15 分钟，锁定信息与计数都写回数据库。
     */
    private R<Employee> handleLoginFailure(Employee emp, LocalDateTime now) {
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
            return R.error("密码连续错误 " + MAX_FAIL_COUNT + " 次，账号已锁定 " + LOCK_MINUTES + " 分钟");
        }

        employeeService.update(update);
        log.info("账号 {} 登录失败，第 {} 次", emp.getUsername(), count);
        return R.error("用户名或密码错误，还可尝试 " + (MAX_FAIL_COUNT - count) + " 次");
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
    public R<String> updatePassword(HttpServletRequest request, @RequestBody Map<String, String> map) {
        Long employeeId = (Long) request.getSession().getAttribute("employee");
        if (employeeId == null) {
            return R.error("请先登录");
        }
        String oldPassword = map.get("oldPassword");
        String newPassword = map.get("newPassword");

        Employee emp = employeeService.getById(employeeId);
        if (emp == null) {
            return R.error("员工不存在");
        }
        if (!emp.getPassword().equals(DigestUtils.md5DigestAsHex(oldPassword.getBytes()))) {
            return R.error("原密码不正确");
        }
        String message = EmployeePasswordPolicy.check(newPassword);
        if (message != null) {
            log.info("修改密码失败：{}", message);
            return R.error(message);
        }
        emp.setPassword(DigestUtils.md5DigestAsHex(newPassword.getBytes()));
        employeeService.updateById(emp);
        log.info("员工 {} 密码修改成功", emp.getUsername());
        return R.success("密码修改成功");
    }

    /**
     * 员工退出
     */
    @PostMapping("/logout")
    public R<String> logout(HttpServletRequest request) {
        request.getSession().removeAttribute("employee");
        return R.success("退出成功");
    }
}

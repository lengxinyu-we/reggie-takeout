package com.itheima.reggie;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.itheima.reggie.common.Result;
import com.itheima.reggie.common.exception.BusinessException;
import com.itheima.reggie.controller.EmployeeController;
import com.itheima.reggie.controller.UserController;
import com.itheima.reggie.entity.Employee;
import com.itheima.reggie.entity.User;
import com.itheima.reggie.mapper.UserMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpSession;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * 登录与注册功能测试（统一响应版本）
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
public class LoginTests {

    private static final String LINE = "============================================================";

    @Autowired
    private EmployeeController employeeController;

    @Autowired
    private UserController userController;

    @Autowired
    private UserMapper userMapper;

    /**
     * 1、员工登录成功：code 200
     */
    @Test
    public void employeeLoginSuccess() {
        System.out.println(LINE);
        System.out.println("【员工登录】用户名 admin，密码 123456（正确）");
        MockHttpServletRequest request = new MockHttpServletRequest();

        Employee employee = new Employee();
        employee.setUsername("admin");
        employee.setPassword("123456");

        Result<Employee> result = employeeController.login(request, employee);
        System.out.println("响应结果：" + result);
        System.out.println("Session 中的 employee：" + request.getSession().getAttribute("employee"));
        assertEquals(200, result.getCode());
        System.out.println(LINE);
    }

    /**
     * 2、员工登录失败：密码错误，code 401
     */
    @Test
    public void employeeLoginFail() {
        System.out.println(LINE);
        System.out.println("【员工登录】用户名 admin，密码 111111（错误）");
        MockHttpServletRequest request = new MockHttpServletRequest();

        Employee employee = new Employee();
        employee.setUsername("admin");
        employee.setPassword("111111");

        Result<Employee> result = employeeController.login(request, employee);
        System.out.println("响应结果：" + result);
        System.out.println("Session 中的 employee：" + request.getSession().getAttribute("employee"));
        assertEquals(401, result.getCode());
        System.out.println(LINE);
    }

    /**
     * 3、员工登录失败：用户名为空，抛业务异常，由全局异常处理器返回 code 400
     */
    @Test
    public void employeeLoginEmptyUsername() {
        System.out.println(LINE);
        System.out.println("【员工登录】用户名留空，密码 123456");
        MockHttpServletRequest request = new MockHttpServletRequest();

        Employee employee = new Employee();
        employee.setUsername("");
        employee.setPassword("123456");

        BusinessException e = assertThrows(BusinessException.class,
                () -> employeeController.login(request, employee));
        System.out.println("抛出业务异常：" + e.getMessage());
        System.out.println("对应状态码：" + e.getResultCode().getCode());
        assertEquals(400, e.getResultCode().getCode());
        System.out.println(LINE);
    }

    /**
     * 4、用户注册：新手机号验证码登录，用户不存在时自动注册
     */
    @Test
    public void userRegister() {
        System.out.println(LINE);
        String phone = "13900001111";
        System.out.println("【用户注册】使用新手机号 " + phone + " 登录，用户不存在则自动注册");

        // 先把该手机号的历史数据清掉，保证每次运行都是“新用户”
        userMapper.delete(new LambdaQueryWrapper<User>().eq(User::getPhone, phone));
        System.out.println("注册前 user 表记录数：" + userMapper.selectCount(null));

        MockHttpSession session = new MockHttpSession();

        // 第一步：获取验证码
        User user = new User();
        user.setPhone(phone);
        Result<String> sendResult = userController.sendMsg(user, session);
        System.out.println("获取验证码响应：" + sendResult);
        String code = (String) session.getAttribute(phone);
        System.out.println("Session 中保存的验证码：" + code);

        // 第二步：手机号 + 验证码登录
        Map<String, String> map = new HashMap<>();
        map.put("phone", phone);
        map.put("code", code);
        Result<User> loginResult = userController.login(map, session);
        System.out.println("登录响应：" + loginResult);
        System.out.println("Session 中的 user：" + session.getAttribute("user"));
        System.out.println("注册后 user 表记录数：" + userMapper.selectCount(null));
        assertEquals(200, loginResult.getCode());
        System.out.println(LINE);
    }

    /**
     * 5、用户登录：已注册手机号直接登录，不再新增用户
     */
    @Test
    public void userLogin() {
        System.out.println(LINE);
        String phone = "13888888888";
        System.out.println("【用户登录】使用已注册手机号 " + phone + " 登录");
        System.out.println("登录前 user 表记录数：" + userMapper.selectCount(null));

        MockHttpSession session = new MockHttpSession();

        User user = new User();
        user.setPhone(phone);
        Result<String> sendResult = userController.sendMsg(user, session);
        System.out.println("获取验证码响应：" + sendResult);
        String code = (String) session.getAttribute(phone);

        Map<String, String> map = new HashMap<>();
        map.put("phone", phone);
        map.put("code", code);
        Result<User> loginResult = userController.login(map, session);
        System.out.println("登录响应：" + loginResult);
        System.out.println("Session 中的 user：" + session.getAttribute("user"));
        System.out.println("登录后 user 表记录数：" + userMapper.selectCount(null));
        assertEquals(200, loginResult.getCode());
        System.out.println(LINE);
    }
}

package com.itheima.reggie.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.itheima.reggie.common.Result;
import com.itheima.reggie.common.ResultCode;
import com.itheima.reggie.common.exception.BusinessException;
import com.itheima.reggie.entity.User;
import com.itheima.reggie.service.CustomerVerificationService;
import com.itheima.reggie.service.UserService;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 用户端：验证码登录（手机号不存在时自动注册），接口统一返回 Result
 */
@Slf4j
@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private CustomerVerificationService verificationService;

    /**
     * 发送手机短信验证码：六位随机数，5 分钟有效，同一会话 60 秒内不能重复获取
     */
    @PostMapping("/sendMsg")
    public Result<String> sendMsg(@RequestBody User user, HttpSession session) {
        String phone = user.getPhone();
        if (!StringUtils.hasText(phone)) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "手机号不能为空");
        }
        long wait = verificationService.waitSeconds(session);
        if (wait > 0) {
            log.info("手机号 {} 获取验证码过于频繁，还需等待 {} 秒", phone, wait);
            return Result.<String>error(ResultCode.PARAM_ERROR,
                    "验证码获取过于频繁，请 " + wait + " 秒后再试").add("retryAfter", wait);
        }
        String code = verificationService.issue(session, phone);
        // 实际项目调用短信服务 API，这里直接输出到控制台并在页面上做本地演示
        log.info("手机号 {} 的六位验证码为：{}，有效期 {} 秒", phone, code, verificationService.expireSeconds());
        return Result.<String>success(code)
                .add("expireIn", verificationService.expireSeconds())
                .add("retryAfter", CustomerVerificationService.RESEND_INTERVAL_SECONDS);
    }

    /**
     * 移动端用户登录
     */
    @PostMapping("/login")
    public Result<User> login(@RequestBody Map<String, String> map, HttpSession session) {
        log.info("登录请求参数：{}", map);
        String phone = map.get("phone");
        String code = map.get("code");
        if (!StringUtils.hasText(phone) || !StringUtils.hasText(code)) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "手机号和验证码不能为空");
        }

        // 1、校验验证码：先判断是否获取、是否过期，再比对内容
        String message = verificationService.verify(session, phone, code);
        if (message != null) {
            log.info("手机号 {} 登录失败：{}", phone, message);
            return Result.error(ResultCode.UNAUTHORIZED, message);
        }

        // 2、判断当前手机号对应的用户是否为新用户，是新用户就自动完成注册
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getPhone, phone);
        User user = userService.getOne(queryWrapper);
        if (user == null) {
            user = new User();
            user.setPhone(phone);
            user.setName("用户" + phone.substring(7));
            user.setStatus(1);
            userService.save(user);     // 自动注册
            log.info("手机号 {} 为新用户，已自动注册，新用户 id = {}", phone, user.getId());
        } else {
            log.info("手机号 {} 已注册，直接登录，用户 id = {}", phone, user.getId());
        }

        // 3、将登录用户的 id 存入 Session
        session.setAttribute("user", user.getId());
        return Result.success(user);
    }
}

package com.itheima.reggie.service;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;

/**
 * 顾客端短信验证码服务
 * <p>
 * 1、使用 SecureRandom 生成 0~999999 的随机整数，再用 %06d 补成六位字符串，
 * 例如 4713 会补成 "004713"，前导零不会丢失；
 * 2、验证码与手机号一起保存在 Session 中，有效期 5 分钟；
 * 3、同一会话两次获取验证码之间至少间隔 60 秒。
 */
@Service
public class CustomerVerificationService {

    /** 验证码有效期：5 分钟 */
    public static final int EXPIRE_SECONDS = 5 * 60;
    /** 同一会话内重新获取的最小间隔：60 秒 */
    public static final int RESEND_INTERVAL_SECONDS = 60;

    private static final String KEY_CODE = "verify:code";
    private static final String KEY_PHONE = "verify:phone";
    private static final String KEY_EXPIRE_AT = "verify:expireAt";
    private static final String KEY_SENT_AT = "verify:sentAt";

    private static final SecureRandom RANDOM = new SecureRandom();

    /**
     * 还可以重新获取验证码的等待秒数，0 表示可以立即获取
     */
    public long waitSeconds(HttpSession session) {
        Object sentAt = session.getAttribute(KEY_SENT_AT);
        if (sentAt == null) {
            return 0;
        }
        long passed = (System.currentTimeMillis() - (long) sentAt) / 1000;
        return passed >= RESEND_INTERVAL_SECONDS ? 0 : RESEND_INTERVAL_SECONDS - passed;
    }

    /**
     * 生成六位验证码并绑定手机号、写入 Session
     */
    public String issue(HttpSession session, String phone) {
        String code = String.format("%06d", RANDOM.nextInt(1_000_000));
        long now = System.currentTimeMillis();
        session.setAttribute(KEY_CODE, code);
        session.setAttribute(KEY_PHONE, phone);
        session.setAttribute(KEY_EXPIRE_AT, now + EXPIRE_SECONDS * 1000L);
        session.setAttribute(KEY_SENT_AT, now);
        return code;
    }

    /**
     * 校验验证码
     *
     * @return 校验通过返回 null，否则返回失败原因
     */
    public String verify(HttpSession session, String phone, String code) {
        Object savedCode = session.getAttribute(KEY_CODE);
        Object savedPhone = session.getAttribute(KEY_PHONE);
        Object expireAt = session.getAttribute(KEY_EXPIRE_AT);
        if (savedCode == null || expireAt == null) {
            return "请先获取验证码";
        }
        if (savedPhone != null && !savedPhone.equals(phone)) {
            return "验证码与手机号不匹配";
        }
        if (System.currentTimeMillis() > (long) expireAt) {
            return "验证码已过期，请重新获取";
        }
        if (!savedCode.equals(code)) {
            return "验证码错误";
        }
        // 验证码一次性使用，登录成功后立即失效
        session.removeAttribute(KEY_CODE);
        session.removeAttribute(KEY_PHONE);
        session.removeAttribute(KEY_EXPIRE_AT);
        return null;
    }

    public int expireSeconds() {
        return EXPIRE_SECONDS;
    }
}

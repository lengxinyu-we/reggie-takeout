package com.itheima.reggie.utils;

import java.util.Random;

/**
 * 随机生成验证码工具类
 */
public class ValidateCodeUtils {

    /**
     * 随机生成验证码
     *
     * @param length 长度为4位或者6位
     */
    public static Integer generateValidateCode(int length) {
        int code;
        if (length == 4) {
            code = new Random().nextInt(9999);          // 生成 0~9999 的随机数
            if (code < 1000) {
                code = code + 1000;                     // 保证验证码为 4 位
            }
        } else if (length == 6) {
            code = new Random().nextInt(999999);        // 生成 0~999999 的随机数
            if (code < 100000) {
                code = code + 100000;                   // 保证验证码为 6 位
            }
        } else {
            throw new RuntimeException("只能生成4位或6位数字验证码");
        }
        return code;
    }

    /**
     * 随机生成指定长度的字符串验证码（字母 + 数字）
     */
    public static String generateValidateCode4String(int length) {
        Random rdm = new Random();
        String hash1 = Integer.toHexString(rdm.nextInt());
        return hash1.substring(0, length);
    }
}

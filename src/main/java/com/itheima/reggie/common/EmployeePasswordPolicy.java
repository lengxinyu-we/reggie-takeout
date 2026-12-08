package com.itheima.reggie.common;

/**
 * 员工密码复杂性策略
 * <p>
 * 设置或修改员工密码时统一调用本类校验：密码长度 8~20 位，
 * 并且必须同时包含英文字母和数字，纯数字或纯英文都视为复杂性太低。
 */
public class EmployeePasswordPolicy {

    public static final int MIN_LENGTH = 8;
    public static final int MAX_LENGTH = 20;

    /**
     * 校验密码是否符合复杂性要求
     *
     * @param password 明文密码
     * @return 校验通过返回 null，否则返回提示信息
     */
    public static String check(String password) {
        if (password == null || password.isBlank()) {
            return "密码不能为空";
        }
        if (password.length() < MIN_LENGTH) {
            return "密码长度不能少于 " + MIN_LENGTH + " 位";
        }
        if (password.length() > MAX_LENGTH) {
            return "密码长度不能超过 " + MAX_LENGTH + " 位";
        }
        boolean hasLetter = false;
        boolean hasDigit = false;
        for (char c : password.toCharArray()) {
            if (c >= 'a' && c <= 'z' || c >= 'A' && c <= 'Z') {
                hasLetter = true;
            } else if (c >= '0' && c <= '9') {
                hasDigit = true;
            }
        }
        if (!hasLetter || !hasDigit) {
            return "密码复杂性太低，请同时包含英文字母和数字";
        }
        return null;
    }

    public static boolean isValid(String password) {
        return check(password) == null;
    }
}

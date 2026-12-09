package com.itheima.reggie.common;

/**
 * 统一响应的状态码
 * 200 成功、400 参数为空、401 用户名或密码错误、403 无权限、423 账号锁定、500 服务器异常
 */
public enum ResultCode {

    SUCCESS(200, "操作成功"),
    PARAM_ERROR(400, "请求参数不能为空"),
    UNAUTHORIZED(401, "用户名或密码错误"),
    FORBIDDEN(403, "没有访问权限"),
    LOCKED(423, "账号已被锁定"),
    ERROR(500, "服务器内部错误");

    private final Integer code;
    private final String msg;

    ResultCode(Integer code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public Integer getCode() {
        return code;
    }

    public String getMsg() {
        return msg;
    }
}

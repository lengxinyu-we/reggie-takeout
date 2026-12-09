package com.itheima.reggie.common;

import lombok.Data;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 统一响应结果：所有接口都返回这个结构
 * code 取 ResultCode 中的值，2xx 表示成功，4xx 表示参数或业务问题，5xx 表示服务器异常
 *
 * @param <T> 业务数据类型
 */
@Data
public class Result<T> {

    /** 状态码，见 ResultCode */
    private Integer code;

    /** 提示信息 */
    private String msg;

    /** 业务数据 */
    private T data;

    /** 附加数据，例如验证码的剩余重试秒数 */
    private Map<String, Object> extra = new LinkedHashMap<>();

    private Result(Integer code, String msg, T data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

    /** 成功并携带数据 */
    public static <T> Result<T> success(T data) {
        return new Result<>(ResultCode.SUCCESS.getCode(), ResultCode.SUCCESS.getMsg(), data);
    }

    /** 成功但不带数据 */
    public static <T> Result<T> success() {
        return success(null);
    }

    /** 按状态码返回失败，使用状态码自带的提示信息 */
    public static <T> Result<T> error(ResultCode resultCode) {
        return new Result<>(resultCode.getCode(), resultCode.getMsg(), null);
    }

    /** 按状态码返回失败，使用自定义提示信息 */
    public static <T> Result<T> error(ResultCode resultCode, String msg) {
        return new Result<>(resultCode.getCode(), msg, null);
    }

    /** 追加一项附加数据，便于链式调用 */
    public Result<T> add(String key, Object value) {
        this.extra.put(key, value);
        return this;
    }
}

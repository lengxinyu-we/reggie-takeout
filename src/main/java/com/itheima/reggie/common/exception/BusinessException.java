package com.itheima.reggie.common.exception;

import com.itheima.reggie.common.ResultCode;
import lombok.Getter;

/**
 * 业务异常：Controller 里遇到不符合约定的请求时直接抛出，
 * 由 GlobalExceptionHandler 统一转换成 Result 返回
 */
@Getter
public class BusinessException extends RuntimeException {

    /** 对应的状态码 */
    private final ResultCode resultCode;

    public BusinessException(ResultCode resultCode) {
        super(resultCode.getMsg());
        this.resultCode = resultCode;
    }

    public BusinessException(ResultCode resultCode, String msg) {
        super(msg);
        this.resultCode = resultCode;
    }
}

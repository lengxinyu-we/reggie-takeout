package com.itheima.reggie.common;

import com.itheima.reggie.common.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.http.converter.HttpMessageNotReadableException;

/**
 * 全局异常处理器：Controller 抛出的异常在这里统一转换成 Result，
 * 保证客户端拿到的永远是 code + msg + data 这一个结构
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 业务异常：按异常携带的状态码返回，例如参数为空返回 400
     */
    @ExceptionHandler(BusinessException.class)
    public Result<Void> handleBusinessException(BusinessException e) {
        log.warn("业务异常：code={}，msg={}", e.getResultCode().getCode(), e.getMessage());
        return Result.error(e.getResultCode(), e.getMessage());
    }

    /**
     * 请求体缺失或 JSON 结构对不上（例如该传数组却传了对象）：返回 400，
     * 否则会落到下面的 Exception 分支变成 500，让人误以为是服务端出错
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public Result<Void> handleNotReadable(HttpMessageNotReadableException e) {
        log.warn("请求体解析失败：{}", e.getMessage());
        return Result.error(ResultCode.PARAM_ERROR, "请求体格式错误，需要一个 id 数组");
    }

    /**
     * 其他未预料的异常：统一返回 500，避免把堆栈直接暴露给客户端
     */
    @ExceptionHandler(Exception.class)
    public Result<Void> handleException(Exception e) {
        log.error("系统异常：{}", e.getMessage(), e);
        return Result.error(ResultCode.ERROR, "服务器内部错误：" + e.getMessage());
    }
}

package com.itheima.reggie.common;

/**
 * 基于 ThreadLocal 封装的工具类，用于保存和获取当前登录用户的 id
 */
public class BaseContext {

    private static final ThreadLocal<Long> THREAD_LOCAL = new ThreadLocal<>();

    public static void setCurrentId(Long id) {
        THREAD_LOCAL.set(id);
    }

    public static Long getCurrentId() {
        return THREAD_LOCAL.get();
    }
}

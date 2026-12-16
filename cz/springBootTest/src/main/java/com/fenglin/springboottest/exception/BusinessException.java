package com.fenglin.springboottest.exception;

/**
 * 业务校验异常，由全局异常处理器转换为 400 响应。
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}

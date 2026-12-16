package com.fenglin.springboottest.exception;

/**
 * 未认证 / 无权限异常，对应 HTTP 401。
 */
public class UnauthorizedException extends RuntimeException {

    public UnauthorizedException(String message) {
        super(message);
    }
}

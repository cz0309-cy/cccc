package com.fenglin.springboottest.dto;

/**
 * 注册请求体。
 * captchaId 来自 /api/auth/captcha 返回的 uuid。
 */
public record RegisterRequest(String username, String password, String code, String captchaId) {
}

package com.fenglin.springboottest.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 注册鉴权拦截器：
 * - /api/items/manage/** 仅管理员 JWT 可访问
 * - /api/trade/**        任意已登录用户可访问
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new AuthInterceptor(true))
                .addPathPatterns("/api/items/manage/**");
        registry.addInterceptor(new AuthInterceptor(false))
                .addPathPatterns("/api/trade/**");
    }
}

package com.fenglin.springboottest.config;

import com.fenglin.springboottest.exception.UnauthorizedException;
import com.fenglin.springboottest.util.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 管理接口鉴权拦截器：仅放行携带有效管理员 JWT 的写操作。
 * 读接口（GET）保持公开，供首页展示/搜索使用。
 */
public class AuthInterceptor implements HandlerInterceptor {

    /** 是否要求管理员角色；false 时任意已登录用户可访问 */
    private final boolean requireAdmin;

    public AuthInterceptor(boolean requireAdmin) {
        this.requireAdmin = requireAdmin;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // 预检请求直接放行
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        String auth = request.getHeader("Authorization");
        if (auth == null || !auth.startsWith("Bearer ")) {
            throw new UnauthorizedException("请先登录");
        }
        String token = auth.substring(7).trim();
        JwtUtil.Claims claims;
        try {
            claims = JwtUtil.parse(token);
        } catch (IllegalArgumentException e) {
            throw new UnauthorizedException("登录已失效，请重新登录");
        }
        if (requireAdmin && !"ADMIN".equals(claims.role())) {
            throw new UnauthorizedException("无管理员权限");
        }
        // 把账号放进 request，便于审计 / 归属判定
        request.setAttribute("authUser", claims.username());
        return true;
    }
}

package com.fenglin.springboottest.controller;

import com.fenglin.springboottest.common.Result;
import com.fenglin.springboottest.dto.LoginRequest;
import com.fenglin.springboottest.dto.RegisterRequest;
import com.fenglin.springboottest.entity.SysUser;
import com.fenglin.springboottest.service.SysUserService;
import com.fenglin.springboottest.util.CaptchaUtil;
import com.fenglin.springboottest.util.PasswordUtil;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import static com.fenglin.springboottest.util.JwtUtil.generate;

/**
 * 认证接口：图片验证码、登录、注册。
 * 与前端 src/api/auth.js 的调用路径保持一致。
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final long CAPTCHA_TTL_MS = 5 * 60 * 1000L;

    private final SysUserService userService;
    private final ConcurrentHashMap<String, CaptchaEntry> captchaStore = new ConcurrentHashMap<>();

    public AuthController(SysUserService userService) {
        this.userService = userService;
    }

    /**
     * 获取图片验证码，返回 uuid 与 base64 图片。
     */
    @GetMapping("/captcha")
    public Result<Map<String, String>> captcha() {
        evictExpiredCaptchas();
        CaptchaUtil.Captcha captcha = CaptchaUtil.generate();
        String uuid = UUID.randomUUID().toString().replace("-", "");
        captchaStore.put(uuid, new CaptchaEntry(captcha.text(), System.currentTimeMillis() + CAPTCHA_TTL_MS));
        return Result.ok(Map.of("uuid", uuid, "img", captcha.image()));
    }

    /**
     * 登录：校验账号密码，成功返回演示 token。
     */
    @PostMapping("/login")
    public ResponseEntity<Result<Map<String, String>>> login(@RequestBody LoginRequest request) {
        String username = request.username() == null ? "" : request.username().trim();
        if (username.isEmpty() || request.password() == null || request.password().isEmpty()) {
            return badRequest("请输入账号和密码");
        }

        SysUser user = userService.getByUsername(username);
        if (user == null || !PasswordUtil.matches(request.password(), user.getPassword())) {
            return badRequest("账号或密码错误");
        }
        if (user.getStatus() == null || user.getStatus() != 1) {
            return badRequest("账号已被禁用");
        }

        // 签发真正的 JWT：admin 为管理员角色，其余为普通用户
        String role = "admin".equalsIgnoreCase(user.getUsername()) ? "ADMIN" : "USER";
        String token = generate(user.getUsername(), role);
        return ResponseEntity.ok(Result.ok(Map.of(
                "token", token,
                "username", user.getUsername(),
                "role", role)));
    }

    /**
     * 注册：先校验图片验证码（一次性），再创建账号。
     */
    @PostMapping("/register")
    public ResponseEntity<Result<Void>> register(@RequestBody RegisterRequest request) {
        String username = request.username() == null ? "" : request.username().trim();
        String password = request.password() == null ? "" : request.password();

        if (username.length() < 2 || username.length() > 20) {
            return badRequest("账号需为 2-20 个字符");
        }
        if (password.length() < 6 || password.length() > 20) {
            return badRequest("密码需为 6-20 位");
        }
        if (request.code() == null || request.code().isBlank()) {
            return badRequest("请输入验证码");
        }

        CaptchaEntry entry = captchaStore.remove(request.captchaId());
        if (entry == null || entry.expireAt() < System.currentTimeMillis()
                || !entry.text().equalsIgnoreCase(request.code().trim())) {
            return badRequest("验证码错误或已过期");
        }

        userService.register(username, password);
        return ResponseEntity.ok(Result.ok(null));
    }

    private <T> ResponseEntity<Result<T>> badRequest(String message) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Result.fail(message));
    }

    private void evictExpiredCaptchas() {
        long now = System.currentTimeMillis();
        captchaStore.entrySet().removeIf(e -> e.getValue().expireAt() < now);
    }

    private record CaptchaEntry(String text, long expireAt) {
    }
}

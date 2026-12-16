package com.fenglin.springboottest.util;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;

/**
 * 轻量 JWT 工具（零第三方依赖，基于 JDK HMAC-SHA256）。
 * 演示用途：签名密钥默认为内置常量，可通过 JVM 参数 -Djwt.secret=xxx 覆盖。
 * Payload 携带 sub(账号)、role(角色)、iat/exp(时间戳，秒)。
 */
public final class JwtUtil {

    private static final String ALG = "HmacSHA256";
    private static final byte[] SECRET = System.getProperty("jwt.secret",
            "arena-breakout-demo-secret-2026-change-me").getBytes(StandardCharsets.UTF_8);
    /** 默认有效期 24 小时 */
    private static final long EXPIRE_SECONDS = 24 * 60 * 60;

    private static final Base64.Encoder ENCODER = Base64.getUrlEncoder().withoutPadding();
    private static final Base64.Decoder DECODER = Base64.getUrlDecoder();

    private JwtUtil() {
    }

    /** 生成 token，role 传 ADMIN 表示管理员。 */
    public static String generate(String username, String role) {
        long now = System.currentTimeMillis() / 1000;
        String header = "{\"alg\":\"HS256\",\"typ\":\"JWT\"}";
        String payload = "{\"sub\":\"" + escape(username) + "\",\"role\":\"" + escape(role)
                + "\",\"iat\":" + now + ",\"exp\":" + (now + EXPIRE_SECONDS) + "}";
        String head = ENCODER.encodeToString(header.getBytes(StandardCharsets.UTF_8));
        String body = ENCODER.encodeToString(payload.getBytes(StandardCharsets.UTF_8));
        String sign = sign(head + "." + body);
        return head + "." + body + "." + sign;
    }

    /**
     * 校验并解析 token。签名错误、格式错误、过期都会抛出 IllegalArgumentException。
     */
    public static Claims parse(String token) {
        if (token == null || token.isBlank()) {
            throw new IllegalArgumentException("缺少 token");
        }
        String[] parts = token.split("\\.");
        if (parts.length != 3) {
            throw new IllegalArgumentException("token 格式错误");
        }
        String expected = sign(parts[0] + "." + parts[1]);
        if (!MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8),
                parts[2].getBytes(StandardCharsets.UTF_8))) {
            throw new IllegalArgumentException("token 签名无效");
        }
        String payload;
        try {
            payload = new String(DECODER.decode(parts[1]), StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new IllegalArgumentException("token 内容损坏");
        }
        String username = extract(payload, "sub");
        String role = extract(payload, "role");
        long exp = Long.parseLong(extract(payload, "exp"));
        if (exp < System.currentTimeMillis() / 1000) {
            throw new IllegalArgumentException("token 已过期");
        }
        return new Claims(username, role, exp);
    }

    /** 校验 token 是否有效，返回账号；无效返回 null。 */
    public static String validUsername(String token) {
        try {
            return parse(token).username();
        } catch (Exception e) {
            return null;
        }
    }

    private static String sign(String data) {
        try {
            Mac mac = Mac.getInstance(ALG);
            mac.init(new SecretKeySpec(SECRET, ALG));
            return ENCODER.encodeToString(mac.doFinal(data.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException("签名计算失败", e);
        }
    }

    private static String extract(String json, String key) {
        String marker = "\"" + key + "\":";
        int i = json.indexOf(marker);
        if (i < 0) {
            throw new IllegalArgumentException("token 缺少字段: " + key);
        }
        i += marker.length();
        if (json.charAt(i) == '"') {
            int end = json.indexOf('"', i + 1);
            return json.substring(i + 1, end);
        }
        int end = i;
        while (end < json.length() && (Character.isDigit(json.charAt(end)) || json.charAt(end) == '-')) {
            end++;
        }
        return json.substring(i, end);
    }

    private static String escape(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    /** 解析出的声明。 */
    public record Claims(String username, String role, long exp) {
    }
}

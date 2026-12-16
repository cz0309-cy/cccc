package com.fenglin.springboottest.util;

import javax.imageio.ImageIO;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * 本地生成图片验证码（无需第三方依赖）。
 */
public final class CaptchaUtil {

    private static final char[] CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789".toCharArray();
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int WIDTH = 118;
    private static final int HEIGHT = 38;
    private static final int LENGTH = 5;
    private static final Color[] PALETTE = {
            new Color(0xff, 0x6b, 0x1a),
            new Color(0xff, 0xb4, 0x54),
            new Color(0xe9, 0xec, 0xea),
            new Color(0xb9, 0xc0, 0xc4)
    };

    private CaptchaUtil() {
    }

    public record Captcha(String text, String image) {
    }

    public static Captcha generate() {
        StringBuilder text = new StringBuilder(LENGTH);
        for (int i = 0; i < LENGTH; i++) {
            text.append(CHARS[RANDOM.nextInt(CHARS.length)]);
        }

        BufferedImage image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(new Color(0x15, 0x19, 0x1c));
            g.fillRect(0, 0, WIDTH, HEIGHT);

            g.setColor(new Color(255, 255, 255, 14));
            for (int x = 0; x < WIDTH; x += 12) {
                g.drawLine(x, 0, x, HEIGHT);
            }
            for (int y = 0; y < HEIGHT; y += 12) {
                g.drawLine(0, y, WIDTH, y);
            }

            g.setStroke(new BasicStroke(1f));
            for (int i = 0; i < 4; i++) {
                g.setColor(withAlpha(PALETTE[RANDOM.nextInt(PALETTE.length)], 70));
                g.drawLine(RANDOM.nextInt(WIDTH), RANDOM.nextInt(HEIGHT),
                        RANDOM.nextInt(WIDTH), RANDOM.nextInt(HEIGHT));
            }

            g.setFont(new Font("Microsoft YaHei", Font.BOLD, 21));
            for (int i = 0; i < text.length(); i++) {
                AffineTransform original = g.getTransform();
                g.translate(13 + i * 21, HEIGHT / 2 + RANDOM.nextInt(7) - 3);
                g.rotate(Math.toRadians(RANDOM.nextInt(30) - 15));
                g.setColor(PALETTE[RANDOM.nextInt(PALETTE.length)]);
                g.drawString(String.valueOf(text.charAt(i)), 0, 0);
                g.setTransform(original);
            }

            g.setColor(new Color(255, 255, 255, 45));
            for (int i = 0; i < 20; i++) {
                g.fillRect(RANDOM.nextInt(WIDTH), RANDOM.nextInt(HEIGHT), 2, 2);
            }
        } finally {
            g.dispose();
        }

        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            ImageIO.write(image, "png", out);
            String base64 = Base64.getEncoder().encodeToString(out.toByteArray());
            return new Captcha(text.toString(), "data:image/png;base64," + base64);
        } catch (Exception e) {
            throw new IllegalStateException("验证码图片生成失败", e);
        }
    }

    private static Color withAlpha(Color color, int alpha) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha);
    }
}

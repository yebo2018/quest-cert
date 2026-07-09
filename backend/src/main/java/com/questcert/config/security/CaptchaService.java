package com.questcert.config.security;

import lombok.Data;
import org.springframework.stereotype.Service;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.util.Base64;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

import javax.imageio.ImageIO;

/**
 * 图形算术验证码服务。
 *
 * <p>纯内存实现（ConcurrentHashMap + 过期时间戳），不依赖 Redis。
 * 验证码在登录/注册连续失败达到阈值后才要求，正常用户零摩擦，
 * 撞库脚本一旦触发失败计数即被验证码挡住。</p>
 */
@Service
public class CaptchaService {

    /** 验证码有效期（毫秒） */
    private static final long EXPIRE_MS = 2 * 60 * 1000L;

    private final Map<String, Entry> store = new ConcurrentHashMap<>();

    @Data
    public static class CaptchaResult {
        private String captchaId;
        /** data:image/png;base64,.... */
        private String imageBase64;
    }

    private record Entry(String answer, long expireAt) {
    }

    /** 生成一张算术验证码图片 */
    public CaptchaResult generate() {
        int a = ThreadLocalRandom.current().nextInt(1, 10);
        int b = ThreadLocalRandom.current().nextInt(1, 10);
        boolean plus = ThreadLocalRandom.current().nextBoolean();
        int answer = plus ? a + b : Math.max(a, b) - Math.min(a, b);
        String expr = (plus ? a + " + " + b : Math.max(a, b) + " - " + Math.min(a, b)) + " = ?";

        String id = UUID.randomUUID().toString().replace("-", "");
        store.put(id, new Entry(String.valueOf(answer), System.currentTimeMillis() + EXPIRE_MS));
        cleanup();

        String base64 = renderImage(expr);
        CaptchaResult result = new CaptchaResult();
        result.setCaptchaId(id);
        result.setImageBase64("data:image/png;base64," + base64);
        return result;
    }

    /**
     * 校验验证码（一次性，校验后立即失效）。
     * @return true 通过
     */
    public boolean verify(String captchaId, String input) {
        if (captchaId == null || input == null) {
            return false;
        }
        Entry entry = store.remove(captchaId);
        if (entry == null || entry.expireAt() < System.currentTimeMillis()) {
            return false;
        }
        return entry.answer().equalsIgnoreCase(input.trim());
    }

    private String renderImage(String text) {
        int width = 130, height = 44;
        BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        // 背景
        g.setColor(new Color(245, 247, 250));
        g.fillRect(0, 0, width, height);
        // 干扰线
        ThreadLocalRandom r = ThreadLocalRandom.current();
        for (int i = 0; i < 6; i++) {
            g.setColor(new Color(r.nextInt(150, 220), r.nextInt(150, 220), r.nextInt(150, 220)));
            g.drawLine(r.nextInt(width), r.nextInt(height), r.nextInt(width), r.nextInt(height));
        }
        // 文本
        g.setColor(new Color(51, 102, 204));
        g.setFont(new Font("SansSerif", Font.BOLD, 24));
        g.drawString(text, 12, 30);
        g.dispose();

        try {
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(img, "png", baos);
            return Base64.getEncoder().encodeToString(baos.toByteArray());
        } catch (Exception e) {
            throw new RuntimeException("验证码生成失败", e);
        }
    }

    private void cleanup() {
        if (store.size() > 1000) {
            long now = System.currentTimeMillis();
            store.entrySet().removeIf(e -> e.getValue().expireAt() < now);
        }
    }
}

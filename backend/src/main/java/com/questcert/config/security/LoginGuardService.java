package com.questcert.config.security;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 登录防暴破服务（IP 维度，内存实现，不依赖 Redis）。
 *
 * <p>弥补"账号锁定可被攻击者换账号绕过"的漏洞：
 * <ul>
 *   <li>按客户端 IP 统计登录失败次数；</li>
 *   <li>失败达到 {@link #CAPTCHA_THRESHOLD} 后要求图形验证码；</li>
 *   <li>失败达到 {@link #BLOCK_THRESHOLD} 后临时封禁该 IP {@link #BLOCK_MINUTES} 分钟。</li>
 * </ul>
 * 计数在滑动窗口 {@link #WINDOW_MS} 内累积，登录成功即清零。</p>
 */
@Service
public class LoginGuardService {

    /** 失败达到该次数后要求验证码 */
    private static final int CAPTCHA_THRESHOLD = 2;
    /** 失败达到该次数后封禁 IP */
    private static final int BLOCK_THRESHOLD = 10;
    /** 封禁时长（分钟） */
    private static final int BLOCK_MINUTES = 15;
    /** 失败计数滑动窗口（毫秒） */
    private static final long WINDOW_MS = 10 * 60 * 1000L;

    private static class Counter {
        final AtomicInteger fails = new AtomicInteger(0);
        volatile long windowStart = System.currentTimeMillis();
        volatile long blockUntil = 0L;
    }

    private final Map<String, Counter> counters = new ConcurrentHashMap<>();

    private Counter counter(String ip) {
        return counters.computeIfAbsent(ip, k -> new Counter());
    }

    /** 该 IP 是否已被临时封禁 */
    public boolean isBlocked(String ip) {
        Counter c = counters.get(ip);
        return c != null && c.blockUntil > System.currentTimeMillis();
    }

    /** 剩余封禁分钟数（向上取整，最小 1） */
    public long blockRemainMinutes(String ip) {
        Counter c = counters.get(ip);
        if (c == null || c.blockUntil <= System.currentTimeMillis()) {
            return 0;
        }
        return Math.max(1, (c.blockUntil - System.currentTimeMillis()) / 60000 + 1);
    }

    /** 当前 IP 是否需要图形验证码 */
    public boolean captchaRequired(String ip) {
        Counter c = counters.get(ip);
        if (c == null) {
            return false;
        }
        rollWindow(c);
        return c.fails.get() >= CAPTCHA_THRESHOLD;
    }

    /** 记录一次登录失败，必要时封禁 */
    public void recordFailure(String ip) {
        Counter c = counter(ip);
        rollWindow(c);
        int n = c.fails.incrementAndGet();
        if (n >= BLOCK_THRESHOLD) {
            c.blockUntil = System.currentTimeMillis() + BLOCK_MINUTES * 60_000L;
        }
    }

    /** 登录成功，清零计数 */
    public void recordSuccess(String ip) {
        counters.remove(ip);
    }

    private void rollWindow(Counter c) {
        long now = System.currentTimeMillis();
        if (now - c.windowStart > WINDOW_MS) {
            c.windowStart = now;
            c.fails.set(0);
        }
    }

    /** 从请求中解析客户端真实 IP（兼容反向代理） */
    public String clientIp(HttpServletRequest request) {
        String xff = request.getHeader("X-Forwarded-For");
        if (StringUtils.hasText(xff)) {
            return xff.split(",")[0].trim();
        }
        String real = request.getHeader("X-Real-IP");
        if (StringUtils.hasText(real)) {
            return real.trim();
        }
        return request.getRemoteAddr();
    }
}

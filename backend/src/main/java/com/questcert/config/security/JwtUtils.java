package com.questcert.config.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;

@Slf4j
@Component
public class JwtUtils {

    /** application.yml 默认 JWT secret 标记（生产必须替换）。 */
    private static final String INSECURE_DEFAULT_MARKER = "CHANGE_ME_IN_PRODUCTION";

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private long expiration;

    /**
     * 启动时检查 JWT secret 是否仍为占位默认值。生产环境使用默认值 = 任何人可伪造 token，
     * 属于严重安全隐患，务必通过环境变量 JWT_SECRET 注入随机长字符串。
     */
    @PostConstruct
    public void warnIfUsingInsecureDefault() {
        if (secret != null && secret.contains(INSECURE_DEFAULT_MARKER)) {
            log.warn("==================================================================");
            log.warn("  [SECURITY WARNING] JWT secret 仍是仓库默认值！");
            log.warn("  任何持有源代码的人都可用该密钥伪造任意角色（含 SUPER_ADMIN）的 token。");
            log.warn("  生产部署前请设置环境变量 JWT_SECRET：");
            log.warn("    export JWT_SECRET=\"生成一段>=32字节的随机字符串\"  # 例: openssl rand -base64 48");
            log.warn("==================================================================");
        }
        if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException(
                    "jwt.secret 长度不足 32 字节，HMAC-SHA256 签名会失败；请设置更长的 JWT_SECRET。");
        }
    }

    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public String generateToken(Long userId, String username, List<String> roles) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expiration);

        return Jwts.builder()
                .subject(String.valueOf(userId))
                .claim("username", username)
                .claim("roles", roles)
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(getSigningKey())
                .compact();
    }

    public Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public boolean validateToken(String token) {
        try {
            parseToken(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    public Long getUserId(String token) {
        return Long.parseLong(parseToken(token).getSubject());
    }

    public String getUsername(String token) {
        return parseToken(token).get("username", String.class);
    }

    @SuppressWarnings("unchecked")
    public List<String> getRoles(String token) {
        return parseToken(token).get("roles", List.class);
    }

    public long getExpiration() {
        return expiration;
    }
}

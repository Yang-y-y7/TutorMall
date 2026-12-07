package com.example.tutormall.common.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.UUID;

/**
 * JWT 生成与解析
 * <p>token 内只放 userId / username / userType / jti，角色权限不放进 token，
 * 避免改权限后旧 token 仍持有旧权限；权限从 Redis 中的登录态读取。</p>
 */
@Component
public class JwtTokenProvider {

    private final SecretKey key;
    private final long expireSeconds;
    private final String header;
    private final String prefix;

    public JwtTokenProvider(@Value("${tutor.jwt.secret}") String secret,
                            @Value("${tutor.jwt.expire-seconds:7200}") long expireSeconds,
                            @Value("${tutor.jwt.header:Authorization}") String header,
                            @Value("${tutor.jwt.prefix:Bearer }") String prefix) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expireSeconds = expireSeconds;
        this.header = header;
        this.prefix = prefix;
    }

    /**
     * 生成 token，并回填 jti 到 loginUser
     */
    public String createToken(LoginUser loginUser) {
        String jti = UUID.randomUUID().toString().replace("-", "");
        Date now = new Date();
        Date expiration = new Date(now.getTime() + expireSeconds * 1000L);

        String token = Jwts.builder()
                .id(jti)
                .subject(String.valueOf(loginUser.getUserId()))
                .claim("username", loginUser.getUsername())
                .claim("userType", loginUser.getUserType())
                .issuedAt(now)
                .expiration(expiration)
                .signWith(key)
                .compact();

        loginUser.setJti(jti);
        return token;
    }

    public Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public Long getUserId(Claims claims) {
        return Long.valueOf(claims.getSubject());
    }

    public String getJti(Claims claims) {
        return claims.getId();
    }

    /**
     * token 剩余有效秒数，用于黑名单 TTL
     */
    public long getRemainingSeconds(Claims claims) {
        Date expiration = claims.getExpiration();
        long remaining = (expiration.getTime() - System.currentTimeMillis()) / 1000L;
        return Math.max(remaining, 0L);
    }

    public String getHeader() {
        return header;
    }

    public String getPrefix() {
        return prefix;
    }

    public long getExpireSeconds() {
        return expireSeconds;
    }
}

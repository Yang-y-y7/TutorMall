package com.example.tutormall.common.security;

import com.example.tutormall.common.constant.RedisKeyConstant;
import com.example.tutormall.module.user.entity.SysUser;
import com.example.tutormall.module.user.mapper.SysUserMapper;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

/**
 * JWT 认证过滤器
 * <p>校验链路：解析签名 -> 黑名单校验 -> Redis 登录态命中（未命中回源数据库并回填）
 * -> 写入 SecurityContext。</p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenProvider jwtTokenProvider;
    private final RedisTemplate<String, Object> redisTemplate;
    private final SysUserMapper sysUserMapper;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String token = resolveToken(request);
        if (StringUtils.hasText(token) && SecurityContextHolder.getContext().getAuthentication() == null) {
            try {
                Claims claims = jwtTokenProvider.parseToken(token);
                String jti = claims.getId();
                Long userId = Long.valueOf(claims.getSubject());

                // 1. 黑名单：登出、封禁后的 token 直接拒绝
                if (Boolean.TRUE.equals(redisTemplate.hasKey(RedisKeyConstant.tokenBlacklist(jti)))) {
                    log.debug("token 已进入黑名单，jti={}", jti);
                    throw new IllegalStateException("token revoked");
                }

                // 2. 登录态缓存，未命中则回源数据库
                LoginUser loginUser = (LoginUser) redisTemplate.opsForValue()
                        .get(RedisKeyConstant.loginUser(userId));
                if (loginUser == null) {
                    SysUser user = sysUserMapper.selectById(userId);
                    if (user == null || user.getStatus() == null || user.getStatus() != 1) {
                        throw new IllegalStateException("user unavailable");
                    }
                    loginUser = LoginUser.from(user);
                    redisTemplate.opsForValue().set(RedisKeyConstant.loginUser(userId), loginUser,
                            jwtTokenProvider.getExpireSeconds(), TimeUnit.SECONDS);
                }

                loginUser.setJti(jti);

                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(loginUser, null, loginUser.getAuthorities());
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authentication);
            } catch (Exception e) {
                // 解析失败不抛给前端，交给 AuthenticationEntryPoint 统一返回「未登录」
                SecurityContextHolder.clearContext();
                log.debug("JWT 校验未通过: {}", e.getMessage());
            }
        }

        filterChain.doFilter(request, response);
    }

    private String resolveToken(HttpServletRequest request) {
        String value = request.getHeader(jwtTokenProvider.getHeader());
        if (!StringUtils.hasText(value)) {
            return null;
        }
        String prefix = jwtTokenProvider.getPrefix();
        if (StringUtils.hasText(prefix) && value.startsWith(prefix)) {
            return value.substring(prefix.length()).trim();
        }
        return value.trim();
    }
}

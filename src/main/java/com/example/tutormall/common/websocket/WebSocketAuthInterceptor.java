package com.example.tutormall.common.websocket;

import com.example.tutormall.common.security.JwtTokenProvider;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Map;

/**
 * WebSocket 握手鉴权
 * <p>浏览器 WebSocket 无法自定义请求头，因此 token 通过查询参数传入，
 * 握手阶段完成校验并把 userId 写入会话属性，后续推送直接按 userId 路由。</p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class WebSocketAuthInterceptor implements HandshakeInterceptor {

    private final JwtTokenProvider jwtTokenProvider;

    @Override
    public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response,
                                   WebSocketHandler wsHandler, Map<String, Object> attributes) {
        String token = UriComponentsBuilder.fromUri(request.getURI())
                .build().getQueryParams().getFirst("token");
        if (token == null || token.isBlank()) {
            log.debug("WebSocket 握手缺少 token，拒绝连接");
            return false;
        }
        try {
            Claims claims = jwtTokenProvider.parseToken(token);
            attributes.put("userId", Long.valueOf(claims.getSubject()));
            attributes.put("userType", claims.get("userType"));
            return true;
        } catch (Exception e) {
            log.debug("WebSocket 握手 token 无效：{}", e.getMessage());
            return false;
        }
    }

    @Override
    public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response,
                               WebSocketHandler wsHandler, Exception exception) {
        // 无需处理
    }
}

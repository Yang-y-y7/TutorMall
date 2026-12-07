package com.example.tutormall.common.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 站内信推送 Handler
 * <p>单机维护 userId → session 的映射；多实例部署时需换成 Redis 发布订阅，
 * 这一点写在架构文档的「已知不足」里。</p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class MessageWebSocketHandler extends TextWebSocketHandler {

    private static final Map<Long, WebSocketSession> SESSIONS = new ConcurrentHashMap<>();

    private final ObjectMapper objectMapper;

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        Long userId = userIdOf(session);
        if (userId != null) {
            SESSIONS.put(userId, session);
            log.debug("WebSocket 已连接，userId={}，当前在线 {} 人", userId, SESSIONS.size());
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        Long userId = userIdOf(session);
        if (userId != null) {
            SESSIONS.remove(userId, session);
        }
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) {
        log.debug("WebSocket 传输异常：{}", exception.getMessage());
    }

    /**
     * 给指定用户推送一条消息，离线则直接丢弃（消息本身已落库，用户下次进入消息页仍能看到）
     */
    public boolean push(Long userId, Map<String, Object> payload) {
        WebSocketSession session = SESSIONS.get(userId);
        if (session == null || !session.isOpen()) {
            return false;
        }
        try {
            String json = objectMapper.writeValueAsString(payload);
            synchronized (session) {
                session.sendMessage(new TextMessage(json));
            }
            return true;
        } catch (IOException e) {
            log.debug("WebSocket 推送失败，userId={}：{}", userId, e.getMessage());
            return false;
        }
    }

    public int onlineCount() {
        return SESSIONS.size();
    }

    private Long userIdOf(WebSocketSession session) {
        Object value = session.getAttributes().get("userId");
        return value == null ? null : (Long) value;
    }
}

package com.galgame.portal.websocket;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.net.URI;
import java.time.Instant;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class CommentWebSocketHandler extends TextWebSocketHandler {

    private static final Logger log = LoggerFactory.getLogger(CommentWebSocketHandler.class);

    private final Map<Long, Set<WebSocketSession>> sessions = new ConcurrentHashMap<>();
    private final Map<String, Long> sessionGameIds = new ConcurrentHashMap<>();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        Long gameId = parseGameId(session.getUri());
        if (gameId == null) {
            try {
                session.close(CloseStatus.BAD_DATA);
            } catch (IOException ignored) {
            }
            return;
        }
        sessions.computeIfAbsent(gameId, ignored -> ConcurrentHashMap.newKeySet()).add(session);
        sessionGameIds.put(session.getId(), gameId);
        log.info("Comment websocket connected: sessionId={}, gameId={}", session.getId(), gameId);
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        Long gameId = sessionGameIds.remove(session.getId());
        if (gameId != null) {
            Set<WebSocketSession> group = sessions.get(gameId);
            if (group != null) {
                group.remove(session);
            }
        }
        log.info("Comment websocket closed: sessionId={}, gameId={}, status={}", session.getId(), gameId, status);
    }

    public void broadcast(Long gameId, String type, Long commentId) {
        Set<WebSocketSession> group = sessions.get(gameId);
        if (group == null || group.isEmpty()) {
            return;
        }
        String payload = "{\"type\":\"" + type + "\",\"gameId\":\"" + gameId + "\",\"commentId\":\""
                + commentId + "\",\"timestamp\":\"" + Instant.now() + "\"}";
        for (WebSocketSession session : group) {
            if (!session.isOpen()) {
                continue;
            }
            try {
                session.sendMessage(new TextMessage(payload));
            } catch (IOException exception) {
                log.warn("Failed to send comment websocket message: sessionId={}", session.getId(), exception);
            }
        }
    }

    private Long parseGameId(URI uri) {
        if (uri == null) {
            return null;
        }
        String value = UriComponentsBuilder.fromUri(uri).build().getQueryParams().getFirst("gameId");
        try {
            return value == null ? null : Long.valueOf(value);
        } catch (NumberFormatException exception) {
            return null;
        }
    }
}

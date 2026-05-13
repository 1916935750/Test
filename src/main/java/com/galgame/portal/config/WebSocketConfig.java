package com.galgame.portal.config;

import com.galgame.portal.websocket.CommentWebSocketHandler;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    private final CommentWebSocketHandler commentWebSocketHandler;

    public WebSocketConfig(CommentWebSocketHandler commentWebSocketHandler) {
        this.commentWebSocketHandler = commentWebSocketHandler;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(commentWebSocketHandler, "/ws/comments")
                .setAllowedOrigins("http://localhost:5173", "http://127.0.0.1:5173");
    }
}

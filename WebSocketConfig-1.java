package com.footballstars;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.*;
import org.springframework.web.socket.config.annotation.*;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    private final Set<WebSocketSession> players =
        ConcurrentHashMap.newKeySet();

    @Override
    public void registerWebSocketHandlers(
            WebSocketHandlerRegistry registry) {

        registry.addHandler(new MatchHandler(), "/match")
                .setAllowedOrigins("*");
    }

    private class MatchHandler extends TextWebSocketHandler {

        @Override
        public void afterConnectionEstablished(
                WebSocketSession session) {
            players.add(session);
        }

        @Override
        protected void handleTextMessage(
                WebSocketSession session,
                TextMessage message) {

            for (WebSocketSession player : players) {
                if (player.isOpen() && player != session) {
                    try {
                        player.sendMessage(message);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        }

        @Override
        public void afterConnectionClosed(
                WebSocketSession session,
                CloseStatus status) {
            players.remove(session);
        }
    }
}

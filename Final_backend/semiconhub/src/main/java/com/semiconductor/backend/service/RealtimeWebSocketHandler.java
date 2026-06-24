package com.semiconductor.backend.service;

import java.net.URI;
import java.util.UUID;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import com.semiconductor.backend.config.JwtService;
import com.semiconductor.backend.entity.User;
import com.semiconductor.backend.repository.UserRepository;

@Component
public class RealtimeWebSocketHandler extends TextWebSocketHandler {

    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final RealtimeSocketRegistry registry;

    public RealtimeWebSocketHandler(
            JwtService jwtService,
            UserRepository userRepository,
            RealtimeSocketRegistry registry) {

        this.jwtService = jwtService;
        this.userRepository = userRepository;
        this.registry = registry;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        String token = extractToken(session.getUri());
        if (token == null || token.isBlank()) {
            session.close(CloseStatus.NOT_ACCEPTABLE.withReason("Missing token"));
            return;
        }

        String email = jwtService.extractUsername(token);
        if (!jwtService.isTokenValid(token, email)) {
            session.close(CloseStatus.NOT_ACCEPTABLE.withReason("Invalid token"));
            return;
        }

        User user = userRepository.findByEmail(email)
                .orElse(null);
        if (user == null || user.getUserId() == null) {
            session.close(CloseStatus.NOT_ACCEPTABLE.withReason("User not found"));
            return;
        }

        session.getAttributes().put("userId", user.getUserId());
        registry.register(user.getUserId(), session);

        session.sendMessage(new TextMessage("{\"eventType\":\"connected\",\"messageText\":\"Realtime connected\"}"));
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) {
        // Future extension: client-initiated typing/ping events.
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        Object userId = session.getAttributes().get("userId");
        if (userId instanceof UUID uuid) {
            registry.unregister(uuid, session);
        }
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) throws Exception {
        afterConnectionClosed(session, CloseStatus.SERVER_ERROR);
        super.handleTransportError(session, exception);
    }

    private String extractToken(URI uri) {
        if (uri == null || uri.getQuery() == null) {
            return null;
        }

        for (String pair : uri.getQuery().split("&")) {
            String[] parts = pair.split("=", 2);
            if (parts.length == 2 && "token".equals(parts[0])) {
                return java.net.URLDecoder.decode(parts[1], java.nio.charset.StandardCharsets.UTF_8);
            }
        }

        return null;
    }
}

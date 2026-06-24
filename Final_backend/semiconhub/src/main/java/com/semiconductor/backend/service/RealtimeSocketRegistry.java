package com.semiconductor.backend.service;

import java.io.IOException;
import java.util.Collection;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.semiconductor.backend.dto.response.RealtimeEventResponseDto;

@Service
public class RealtimeSocketRegistry {

    private final ObjectMapper objectMapper;
    private final ConcurrentHashMap<UUID, Set<WebSocketSession>> sessionsByUser = new ConcurrentHashMap<>();

    public RealtimeSocketRegistry(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public void register(UUID userId, WebSocketSession session) {
        sessionsByUser.computeIfAbsent(userId, key -> ConcurrentHashMap.newKeySet()).add(session);
    }

    public void unregister(UUID userId, WebSocketSession session) {
        if (userId == null) {
            return;
        }

        Set<WebSocketSession> sessions = sessionsByUser.get(userId);
        if (sessions == null) {
            return;
        }

        sessions.remove(session);
        if (sessions.isEmpty()) {
            sessionsByUser.remove(userId);
        }
    }

    public void publishToUser(UUID userId, RealtimeEventResponseDto event) {
        if (userId == null || event == null) {
            return;
        }

        Set<WebSocketSession> sessions = sessionsByUser.get(userId);
        if (sessions == null || sessions.isEmpty()) {
            return;
        }

        sendToSessions(sessions, event);
    }

    public void publishToUsers(Collection<UUID> userIds, RealtimeEventResponseDto event) {
        if (userIds == null || event == null) {
            return;
        }

        userIds.forEach(userId -> publishToUser(userId, event));
    }

    private void sendToSessions(Set<WebSocketSession> sessions, RealtimeEventResponseDto event) {
        try {
            String payload = objectMapper.writeValueAsString(event);
            TextMessage message = new TextMessage(payload);
            sessions.removeIf(session -> {
                try {
                    if (!session.isOpen()) {
                        return true;
                    }
                    session.sendMessage(message);
                    return false;
                } catch (IOException ex) {
                    return true;
                }
            });
        } catch (Exception ignored) {
            // Best-effort realtime delivery; REST remains the source of truth.
        }
    }
}

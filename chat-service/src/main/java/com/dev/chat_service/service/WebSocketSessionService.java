package com.dev.chat_service.service;

import com.dev.chat_service.entity.WebSocketSession;

public interface WebSocketSessionService {
    WebSocketSession create(WebSocketSession webSocketSession);

    void deleteSession(String sessionId);
}

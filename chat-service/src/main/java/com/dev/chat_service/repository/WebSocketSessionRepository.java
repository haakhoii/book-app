package com.dev.chat_service.repository;

import com.dev.chat_service.entity.WebSocketSession;
import org.bouncycastle.asn1.x500.style.RFC4519Style;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WebSocketSessionRepository extends MongoRepository<WebSocketSession, String> {
    void deleteBySocketSessionId(String sessionId);

    List<WebSocketSession> findAllByUserIdIn(List<String> userIds);
}

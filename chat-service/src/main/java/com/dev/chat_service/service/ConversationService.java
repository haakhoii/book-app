package com.dev.chat_service.service;

import com.dev.chat_service.dto.request.ConversationRequest;
import com.dev.chat_service.dto.response.ConversationResponse;

import java.util.List;

public interface ConversationService {
    ConversationResponse create(ConversationRequest request);

    List<ConversationResponse> myConversation();
}

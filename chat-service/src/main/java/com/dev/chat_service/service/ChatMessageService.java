package com.dev.chat_service.service;

import com.dev.chat_service.dto.request.ChatMessageRequest;
import com.dev.chat_service.dto.response.ChatMessageResponse;

import java.util.List;

public interface ChatMessageService {
    ChatMessageResponse create(ChatMessageRequest request);

    List<ChatMessageResponse> getMessages(String conversationId);
}

package com.dev.chat_service.mapper;

import com.dev.chat_service.dto.request.ChatMessageRequest;
import com.dev.chat_service.dto.response.ChatMessageResponse;
import com.dev.chat_service.entity.ChatMessage;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ChatMessageMapper {
    ChatMessage toChatMessage(ChatMessageRequest request);

    ChatMessageResponse toChatMessageResponse(ChatMessage chatMessage);
}

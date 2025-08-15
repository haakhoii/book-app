package com.dev.chat_service.controller;

import com.dev.chat_service.dto.ApiResponse;
import com.dev.chat_service.dto.request.ConversationRequest;
import com.dev.chat_service.dto.response.ConversationResponse;
import com.dev.chat_service.service.ConversationService;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequestMapping("/conversations")
public class ConversationController {
    ConversationService conversationService;

    @PostMapping("/create")
    ApiResponse<ConversationResponse> createConversation(@RequestBody @Valid ConversationRequest request) {
        return ApiResponse.<ConversationResponse>builder()
                .result(conversationService.create(request))
                .build();
    }

    @GetMapping("/my-conversations")
    ApiResponse<List<ConversationResponse>> myConversation() {
        return ApiResponse.<List<ConversationResponse>>builder()
                .result(conversationService.myConversation())
                .build();
    }
}

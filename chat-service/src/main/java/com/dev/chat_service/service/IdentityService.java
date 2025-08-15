package com.dev.chat_service.service;

import com.dev.chat_service.dto.request.IntrospectRequest;
import com.dev.chat_service.dto.response.IntrospectResponse;

public interface IdentityService {
    IntrospectResponse introspect(IntrospectRequest request);
}

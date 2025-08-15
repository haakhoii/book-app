package com.dev.identity_service.service;

import com.dev.identity_service.dto.request.UserCreationRequest;
import com.dev.identity_service.dto.response.UserResponse;

public interface UserService {
    UserResponse createUser(UserCreationRequest request);
}

package com.dev.identity_service.service.impl;

import com.dev.event.dto.NotificationEvent;
import com.dev.identity_service.constant.PredefinedRole;
import com.dev.identity_service.dto.ApiResponse;
import com.dev.identity_service.dto.request.ProfileCreationRequest;
import com.dev.identity_service.dto.request.UserCreationRequest;
import com.dev.identity_service.dto.response.UserProfileResponse;
import com.dev.identity_service.dto.response.UserResponse;
import com.dev.identity_service.entity.Role;
import com.dev.identity_service.entity.User;
import com.dev.identity_service.exception.AppException;
import com.dev.identity_service.exception.ErrorCode;
import com.dev.identity_service.mapper.ProfileMapper;
import com.dev.identity_service.mapper.UserMapper;
import com.dev.identity_service.repository.RoleRepository;
import com.dev.identity_service.repository.UserRepository;
import com.dev.identity_service.repository.httpclient.ProfileClient;
import com.dev.identity_service.service.UserService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashSet;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserService {
    UserRepository userRepository;
    RoleRepository roleRepository;
    PasswordEncoder passwordEncoder;
    UserMapper userMapper;
    ProfileClient profileClient;
    ProfileMapper profileMapper;
    KafkaTemplate<String, Object> kafkaTemplate;


    @Override
    public UserResponse createUser(UserCreationRequest request) {
        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            throw new AppException(ErrorCode.USER_EXISTS);
        }

        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new AppException(ErrorCode.INVALID_PASSWORD);
        }

        User user = userMapper.toUser(request);
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        HashSet<Role> roles = new HashSet<>();
        roleRepository.findById(PredefinedRole.USER_ROLE).ifPresent(roles::add);
        user.setRoles(roles);
        user = userRepository.save(user);

        ProfileCreationRequest profileCreationRequest = profileMapper.toProfileCreationRequest(request);
        profileCreationRequest.setUserId(user.getId());
        ApiResponse<UserProfileResponse> profile = profileClient.createProfile(profileCreationRequest);

        UserResponse userResponse = userMapper.toUserResponse(user);
        userResponse.setId(user.getId());
        userResponse.setProfileId(profile.getResult().getId());

        // Publish message to kafka
        NotificationEvent notificationEvent = NotificationEvent.builder()
                .channel("MESSAGE")
                .recipient(request.getEmail())
                .subject("Welcome to my channel")
                .body("Hello! Nice to meet you: " + request.getUsername())
                .build();

        kafkaTemplate.send("notification-delivery", notificationEvent);

        return userResponse;
    }
}

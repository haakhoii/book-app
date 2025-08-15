package com.dev.profile_service.service.impl;

import com.dev.profile_service.dto.ApiResponse;
import com.dev.profile_service.dto.request.ProfileCreationRequest;
import com.dev.profile_service.dto.request.SearchUserRequest;
import com.dev.profile_service.dto.request.UpdateProfileRequest;
import com.dev.profile_service.dto.response.FileResponse;
import com.dev.profile_service.dto.response.UserProfileResponse;
import com.dev.profile_service.entity.UserProfile;
import com.dev.profile_service.exception.AppException;
import com.dev.profile_service.exception.ErrorCode;
import com.dev.profile_service.mapper.UserProfileMapper;
import com.dev.profile_service.repository.UserProfileRepository;
import com.dev.profile_service.repository.httpclient.FileClient;
import com.dev.profile_service.service.UserProfileService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class UserProfileServiceImpl implements UserProfileService {
    UserProfileRepository userProfileRepository;
    UserProfileMapper userProfileMapper;
    FileClient fileClient;

    @Override
    public UserProfileResponse create(ProfileCreationRequest request) {
        UserProfile userProfile = userProfileMapper.toUserProfile(request);
        userProfile = userProfileRepository.save(userProfile);

        return userProfileMapper.toUserProfileResponse(userProfile);
    }

    @Override
    public UserProfileResponse getByUserId(String userId) {
        UserProfile userProfile = userProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        return userProfileMapper.toUserProfileResponse(userProfile);
    }

    @Override
    public UserProfileResponse getProfile(String profileId) {
        UserProfile userProfile = userProfileRepository.findById(profileId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        return userProfileMapper.toUserProfileResponse(userProfile);
    }

    @Override
    public List<UserProfileResponse> getAllProfiles() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN"));
        if (!isAdmin) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }

        List<UserProfile> userProfileList = userProfileRepository.findAll();
        return userProfileList.stream()
                .map(userProfileMapper::toUserProfileResponse)
                .toList();
    }

    @Override
    public UserProfileResponse updateAvatar(MultipartFile file) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String userId = authentication.getName();

        UserProfile profile = userProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        ApiResponse<FileResponse> response = fileClient.uploadMedia(file);
        profile.setAvatar(response.getResult().getUrl());
        userProfileRepository.save(profile);
        return userProfileMapper.toUserProfileResponse(profile);
    }

    @Override
    public List<UserProfileResponse> search(SearchUserRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String userId = authentication.getName();
        List<UserProfile> userProfileList = userProfileRepository.findAllByUsernameLike(request.getKeyword());

        return userProfileList.stream()
                .filter(userProfile -> !userId.equals(userProfile.getUserId()))
                .map(userProfileMapper::toUserProfileResponse)
                .toList();
    }

    @Override
    public UserProfileResponse getMyProfile() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String userId = authentication.getName();

        UserProfile profile = userProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        return userProfileMapper.toUserProfileResponse(profile);
    }

    @Override
    public UserProfileResponse updateMyProfile(UpdateProfileRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String userId = authentication.getName();

        UserProfile profile = userProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        userProfileMapper.updateUserProfile(profile, request);

        return userProfileMapper.toUserProfileResponse(userProfileRepository.save(profile));
    }
}

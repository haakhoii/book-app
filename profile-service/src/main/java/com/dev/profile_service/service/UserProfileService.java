package com.dev.profile_service.service;

import com.dev.profile_service.dto.request.ProfileCreationRequest;
import com.dev.profile_service.dto.request.SearchUserRequest;
import com.dev.profile_service.dto.request.UpdateProfileRequest;
import com.dev.profile_service.dto.response.UserProfileResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface UserProfileService {
    UserProfileResponse create(ProfileCreationRequest request);

    UserProfileResponse getByUserId(String userId);

    UserProfileResponse getProfile(String profileId);

    List<UserProfileResponse> getAllProfiles();

    UserProfileResponse updateAvatar(MultipartFile file);

    List<UserProfileResponse> search(SearchUserRequest request);

    UserProfileResponse getMyProfile();

    UserProfileResponse updateMyProfile(UpdateProfileRequest request);
}

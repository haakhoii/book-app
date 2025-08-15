package com.dev.identity_service.mapper;

import com.dev.identity_service.dto.request.ProfileCreationRequest;
import com.dev.identity_service.dto.request.UserCreationRequest;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ProfileMapper {
    @Mapping(source = "firstname", target = "firstName")
    @Mapping(source = "lastname", target = "lastName")
    ProfileCreationRequest toProfileCreationRequest(UserCreationRequest request);
}

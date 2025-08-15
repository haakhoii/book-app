package com.dev.identity_service.mapper;

import com.dev.identity_service.dto.response.RoleResponse;
import com.dev.identity_service.entity.Role;
import org.mapstruct.Mapper;

import java.util.Set;

@Mapper(componentModel = "spring")
public interface RoleMapper {
    RoleResponse toRoleResponse(Role role);
    Set<RoleResponse> toRoleResponseSet(Set<Role> roles);
}

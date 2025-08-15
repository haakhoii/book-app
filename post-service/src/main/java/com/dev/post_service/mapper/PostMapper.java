package com.dev.post_service.mapper;

import com.dev.post_service.dto.request.PostRequest;
import com.dev.post_service.dto.response.PostResponse;
import com.dev.post_service.entity.Post;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface PostMapper {
    PostResponse toPostResponse(Post post);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updatePost(@MappingTarget Post post, PostRequest request);
}

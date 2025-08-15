package com.dev.post_service.service;

import com.dev.post_service.dto.request.PostRequest;
import com.dev.post_service.dto.response.PageResponse;
import com.dev.post_service.dto.response.PostResponse;

public interface PostService {
    PostResponse createPost(PostRequest request);

    PageResponse<PostResponse> getMyPosts(int page, int size, String keyword, String sort, String userId);

    PostResponse update(String postId, PostRequest request);

    void deletePost(String postId);
}

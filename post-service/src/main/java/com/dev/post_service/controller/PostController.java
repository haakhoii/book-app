package com.dev.post_service.controller;

import com.dev.post_service.dto.ApiResponse;
import com.dev.post_service.dto.request.PostRequest;
import com.dev.post_service.dto.response.PageResponse;
import com.dev.post_service.dto.response.PostResponse;
import com.dev.post_service.service.PostService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PostController {
    PostService postService;

    @PostMapping("/create")
    ApiResponse<PostResponse> createPost(@RequestBody PostRequest request) {
        return ApiResponse.<PostResponse>builder()
                .result(postService.createPost(request))
                .build();
    }

    @GetMapping("/my-posts")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    ApiResponse<PageResponse<PostResponse>> myPosts(
            @RequestParam(value = "page", required = false, defaultValue = "1") int page,
            @RequestParam(value = "size", required = false, defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String sort,
            @RequestParam(required = false) String userId
    ) {
        return ApiResponse.<PageResponse<PostResponse>>builder()
                .result(postService.getMyPosts(page, size, keyword, sort, userId))
                .build();
    }

    @PutMapping("/update/{postId}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    ApiResponse<PostResponse> updatePost(@PathVariable String postId, @RequestBody PostRequest request) {
        return ApiResponse.<PostResponse>builder()
                .result(postService.update(postId, request))
                .build();
    }

    @DeleteMapping("/del/{postId}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    ApiResponse<String> deletePost(@PathVariable String postId) {
        postService.deletePost(postId);
        return ApiResponse.<String>builder()
                .result("Post has been deleted")
                .build();
    }
}

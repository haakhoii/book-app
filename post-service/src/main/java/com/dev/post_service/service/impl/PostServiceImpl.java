package com.dev.post_service.service.impl;

import com.dev.post_service.dto.request.PostRequest;
import com.dev.post_service.dto.response.PageResponse;
import com.dev.post_service.dto.response.PostResponse;
import com.dev.post_service.dto.response.UserProfileResponse;
import com.dev.post_service.entity.Post;
import com.dev.post_service.exception.AppException;
import com.dev.post_service.exception.ErrorCode;
import com.dev.post_service.mapper.PostMapper;
import com.dev.post_service.repository.PostRepository;
import com.dev.post_service.repository.httpclient.ProfileClient;
import com.dev.post_service.service.PostService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PostServiceImpl implements PostService {
    PostRepository postRepository;
    PostMapper postMapper;
    DateTimeFormatter dateTimeFormatter;
    ProfileClient profileClient;

    @Override
    public PostResponse createPost(PostRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String userId = authentication.getName();

        Post post = Post.builder()
                .content(request.getContent())
                .userId(authentication.getName())
                .createdDate(Instant.now())
                .modifiedDate(Instant.now())
                .build();
        post = postRepository.save(post);

        PostResponse postResponse = postMapper.toPostResponse(post);
        postResponse.setCreated(dateTimeFormatter.formatFullDateTime(Instant.now()));
        UserProfileResponse userProfile = profileClient.getProfile(userId).getResult();
        String username = userProfile != null ? userProfile.getUsername() : null;
        postResponse.setUsername(username);

        return postResponse;
    }

    @Override
    public PageResponse<PostResponse> getMyPosts(int page, int size, String keyword, String sort, String userId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String currentUserId = authentication.getName();
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN"));
        if (!isAdmin && StringUtils.hasText(userId)) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }
        String targetUserId = (isAdmin && StringUtils.hasText(userId)) ? userId : currentUserId;

        // Sort
        Sort.Order order = new Sort.Order(Sort.Direction.DESC, "createdDate");
        if (StringUtils.hasText(sort)) {
            Pattern pattern = Pattern.compile("(createdDate|modifiedDate):(asc|desc)", Pattern.CASE_INSENSITIVE);
            Matcher matcher = pattern.matcher(sort.trim());
            if (matcher.matches()) {
                String field = matcher.group(1);
                String direction = matcher.group(2);
                order = new Sort.Order(
                        "asc".equalsIgnoreCase(direction) ? Sort.Direction.ASC : Sort.Direction.DESC,
                        field
                );
            }
        }

        // page
        Pageable pageable = PageRequest.of(page - 1, size, Sort.by(order));
        Page<Post> postPage = StringUtils.hasText(keyword)
                ? postRepository.searchPosts(targetUserId, keyword, pageable)
                : postRepository.findAllByUserId(targetUserId, pageable);

        // get username
        UserProfileResponse userProfile;
        try {
            userProfile = profileClient.getProfile(targetUserId).getResult();
        } catch (AppException e) {
            throw new AppException(ErrorCode.GET_PROFILE_ERROR);
        }
        String username = userProfile != null ? userProfile.getUsername() : null;

        List<PostResponse> postList = postPage.getContent()
                .stream()
                .map(post -> {
                    PostResponse postResponse = postMapper.toPostResponse(post);
                    postResponse.setCreated(dateTimeFormatter.format(post.getCreatedDate()));
                    postResponse.setUsername(username);
                    return postResponse;
                }).toList();

        return PageResponse.<PostResponse>builder()
                .currentPage(page)
                .pageSize(postPage.getSize())
                .totalPages(postPage.getTotalPages())
                .totalElements(postPage.getTotalElements())
                .data(postList)
                .build();
    }

    @Override
    public PostResponse update(String postId, PostRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String userId = authentication.getName();
        boolean isAdmin =authentication.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN"));
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new AppException(ErrorCode.POST_NOT_FOUND));
        if (!isAdmin && !post.getUserId().equals(userId)) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }

        postMapper.updatePost(post, request);
        post.setModifiedDate(Instant.now());
        postRepository.save(post);

        UserProfileResponse userProfile;
        try {
            userProfile = profileClient.getProfile(userId).getResult();
        } catch (AppException e) {
            throw new AppException(ErrorCode.GET_PROFILE_ERROR);
        }
        String username = userProfile != null ? userProfile.getUsername() : null;

        PostResponse postResponse = postMapper.toPostResponse(post);
        postResponse.setUsername(username);
        postResponse.setCreated(dateTimeFormatter.formatFullDateTime(Instant.now()));

        return postResponse;
    }

    @Override
    public void deletePost(String postId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String userId = authentication.getName();
        boolean isAdmin = authentication.getAuthorities().stream()
                        .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN"));
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new AppException(ErrorCode.POST_NOT_FOUND));
        if (!isAdmin && !post.getUserId().equals(userId)) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }

        postRepository.deleteById(postId);
    }

}

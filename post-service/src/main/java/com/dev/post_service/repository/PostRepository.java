package com.dev.post_service.repository;

import com.dev.post_service.entity.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface PostRepository extends MongoRepository<Post, String> {
    @Query("{ 'userId': ?0, 'content': { $regex: ?1, $options: 'i' } }")
    Page<Post> searchPosts(String userId, String keyword, Pageable pageable);

    Page<Post> findAllByUserId(String userId, Pageable pageable);
}

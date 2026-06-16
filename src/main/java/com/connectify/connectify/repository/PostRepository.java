package com.connectify.connectify.repository;

import com.connectify.connectify.entity.Post;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface PostRepository extends JpaRepository<Post, UUID> {
    List<Post> findTop50ByOrderByCreatedAtDesc();
    List<Post> findByAuthorIdOrderByCreatedAtDesc(UUID authorId);
}

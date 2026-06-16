package com.connectify.connectify.service;

import com.connectify.connectify.dto.PostRequest;
import com.connectify.connectify.dto.PostResponse;
import com.connectify.connectify.entity.Post;
import com.connectify.connectify.entity.User;
import com.connectify.connectify.kafka.ActivityEvent;
import com.connectify.connectify.kafka.ActivityPublisher;
import com.connectify.connectify.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PostService {

    private final PostRepository postRepository;
    private final ActivityPublisher activityPublisher;

    @Transactional
    public PostResponse createPost(User author, PostRequest request) {
        Post post = new Post();
        post.setAuthor(author);
        post.setContent(request.content());
        post.setMediaUrl(request.mediaUrl());
        Post savedPost = postRepository.save(post);
        activityPublisher.publish(new ActivityEvent(author.getId(), "POST_CREATED", savedPost.getId(), Instant.now()));
        return toResponse(savedPost);
    }

    @Transactional(readOnly = true)
    public List<PostResponse> feed() {
        return postRepository.findTop50ByOrderByCreatedAtDesc().stream()
            .map(this::toResponse)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<PostResponse> authorPosts(UUID authorId) {
        return postRepository.findByAuthorIdOrderByCreatedAtDesc(authorId).stream()
            .map(this::toResponse)
            .toList();
    }

    private PostResponse toResponse(Post post) {
        return new PostResponse(
            post.getId(),
            post.getAuthor().getId(),
            post.getAuthor().getFullName(),
            post.getContent(),
            post.getMediaUrl(),
            post.getCreatedAt()
        );
    }
}

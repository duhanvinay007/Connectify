package com.connectify.connectify.controller;

import com.connectify.connectify.dto.PostRequest;
import com.connectify.connectify.dto.PostResponse;
import com.connectify.connectify.entity.User;
import com.connectify.connectify.security.CurrentUser;
import com.connectify.connectify.service.PostService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/posts")
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;
    private final CurrentUser currentUser;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PostResponse createPost(Authentication authentication, @Valid @RequestBody PostRequest request) {
        User author = currentUser.get(authentication);
        return postService.createPost(author, request);
    }

    @GetMapping("/feed")
    public List<PostResponse> feed() {
        return postService.feed();
    }

    @GetMapping("/users/{authorId}")
    public List<PostResponse> authorPosts(@PathVariable UUID authorId) {
        return postService.authorPosts(authorId);
    }
}

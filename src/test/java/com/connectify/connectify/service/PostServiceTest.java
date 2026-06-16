package com.connectify.connectify.service;

import com.connectify.connectify.dto.PostRequest;
import com.connectify.connectify.entity.Post;
import com.connectify.connectify.entity.User;
import com.connectify.connectify.kafka.ActivityPublisher;
import com.connectify.connectify.repository.PostRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PostServiceTest {

    @Mock
    private PostRepository postRepository;

    @Mock
    private ActivityPublisher activityPublisher;

    @InjectMocks
    private PostService postService;

    @Test
    void createPostReturnsCreatedPost() {
        User author = new User();
        author.setId(UUID.randomUUID());
        author.setFullName("Vinay Duhan");

        when(postRepository.save(any(Post.class))).thenAnswer(invocation -> {
            Post post = invocation.getArgument(0);
            post.setId(UUID.randomUUID());
            return post;
        });

        var response = postService.createPost(author, new PostRequest("Hello Connectify", null));

        assertThat(response.content()).isEqualTo("Hello Connectify");
        assertThat(response.authorName()).isEqualTo("Vinay Duhan");
    }
}

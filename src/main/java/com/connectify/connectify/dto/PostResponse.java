package com.connectify.connectify.dto;

import java.time.Instant;
import java.util.UUID;

public record PostResponse(UUID id, UUID authorId, String authorName, String content, String mediaUrl, Instant createdAt) {
}

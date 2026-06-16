package com.connectify.connectify.dto;

import com.connectify.connectify.entity.ConnectionStatus;

import java.time.Instant;
import java.util.UUID;

public record ConnectionResponse(UUID id, UUID requesterId, UUID receiverId, ConnectionStatus status, Instant createdAt) {
}

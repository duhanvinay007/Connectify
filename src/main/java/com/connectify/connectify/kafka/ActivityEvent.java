package com.connectify.connectify.kafka;

import java.time.Instant;
import java.util.UUID;

public record ActivityEvent(UUID actorId, String type, UUID targetId, Instant occurredAt) {
}

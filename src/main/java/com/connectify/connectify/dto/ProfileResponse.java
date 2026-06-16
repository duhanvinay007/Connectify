package com.connectify.connectify.dto;

import java.time.Instant;
import java.util.UUID;

public record ProfileResponse(
    UUID userId,
    String fullName,
    String email,
    String headline,
    String bio,
    String location,
    String company,
    String skills,
    String websiteUrl,
    Instant updatedAt
) {
}

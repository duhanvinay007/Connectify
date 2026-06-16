package com.connectify.connectify.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ProfileRequest(
    @NotBlank String headline,
    @Size(max = 2000) String bio,
    String location,
    String company,
    String skills,
    String websiteUrl
) {
}

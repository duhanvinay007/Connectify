package com.connectify.connectify.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PostRequest(
    @NotBlank @Size(max = 3000) String content,
    String mediaUrl
) {
}

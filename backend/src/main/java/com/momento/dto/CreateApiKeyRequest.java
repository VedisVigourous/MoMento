package com.momento.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.Instant;

public record CreateApiKeyRequest(
        @NotBlank(message = "API key name is required")
        String name,

        Instant expiresAt
) {
}

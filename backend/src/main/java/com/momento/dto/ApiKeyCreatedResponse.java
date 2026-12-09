package com.momento.dto;

import com.momento.entity.ApiKey;

import java.time.Instant;
import java.util.UUID;

public record ApiKeyCreatedResponse(
        UUID id,
        String name,
        String keyPrefix,
        String rawKey,
        Instant expiresAt,
        Instant createdAt
) {
    public static ApiKeyCreatedResponse from(ApiKey apiKey, String rawKey) {
        return new ApiKeyCreatedResponse(
                apiKey.getId(),
                apiKey.getName(),
                apiKey.getKeyPrefix(),
                rawKey,
                apiKey.getExpiresAt(),
                apiKey.getCreatedAt()
        );
    }
}

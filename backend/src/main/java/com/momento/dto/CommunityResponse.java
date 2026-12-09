package com.momento.dto;

import com.momento.entity.Community;

import java.time.Instant;
import java.util.UUID;

public record CommunityResponse(
        UUID id,
        String name,
        String slug,
        String description,
        Instant createdAt
) {
    public static CommunityResponse from(Community community) {
        return new CommunityResponse(
                community.getId(),
                community.getName(),
                community.getSlug(),
                community.getDescription(),
                community.getCreatedAt()
        );
    }
}

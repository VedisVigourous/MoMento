package com.momento.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import java.util.UUID;

public record CreateCommunityRequest(
        @NotBlank(message = "Community name is required")
        String name,

        @NotBlank(message = "Community slug is required")
        String slug,

        String description,

        UUID creatorId,

        @Email(message = "Creator email must be valid")
        String creatorEmail,

        String creatorName
) {
    @AssertTrue(message = "Either creatorId or creatorEmail must be provided")
    public boolean hasValidCreator() {
        return creatorId != null || (creatorEmail != null && !creatorEmail.isBlank());
    }
}

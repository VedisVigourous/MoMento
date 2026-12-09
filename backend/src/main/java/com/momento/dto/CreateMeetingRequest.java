package com.momento.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public record CreateMeetingRequest(
        @NotBlank(message = "Meeting title is required")
        String title,

        UUID createdById,

        @Email(message = "Creator email must be valid")
        String creatorEmail,

        String creatorName,

        Instant meetingDate,

        Boolean isPublished,

        List<Map<String, Object>> blocks
) {
    @AssertTrue(message = "Either createdById or creatorEmail must be provided")
    public boolean hasValidCreator() {
        return createdById != null || (creatorEmail != null && !creatorEmail.isBlank());
    }
}

package com.momento.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public record UpdateMeetingRequest(
        @NotBlank(message = "Meeting title is required")
        String title,

        Instant meetingDate,

        Boolean isPublished,

        List<Map<String, Object>> blocks
) {
}

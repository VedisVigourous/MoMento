package com.momento.dto;

import jakarta.validation.constraints.NotNull;

public record PublishMeetingRequest(
        @NotNull(message = "isPublished is required")
        Boolean isPublished
) {
}

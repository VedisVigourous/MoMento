package com.momento.dto;

import com.momento.entity.Meeting;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public record PublicMeetingResponse(
        UUID id,
        String title,
        Instant meetingDate,
        List<Map<String, Object>> blocks,
        Instant updatedAt
) {
    public static PublicMeetingResponse from(Meeting meeting) {
        return new PublicMeetingResponse(
                meeting.getId(),
                meeting.getTitle(),
                meeting.getMeetingDate(),
                meeting.getBlocks(),
                meeting.getUpdatedAt()
        );
    }
}

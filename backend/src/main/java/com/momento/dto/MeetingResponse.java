package com.momento.dto;

import com.momento.entity.Meeting;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public record MeetingResponse(
        UUID id,
        UUID communityId,
        UUID createdById,
        String title,
        Instant meetingDate,
        boolean isPublished,
        List<Map<String, Object>> blocks,
        List<AttendanceResponse> attendances,
        Instant createdAt,
        Instant updatedAt
) {
    public static MeetingResponse from(Meeting meeting, List<AttendanceResponse> attendances) {
        return new MeetingResponse(
                meeting.getId(),
                meeting.getCommunity().getId(),
                meeting.getCreatedBy().getId(),
                meeting.getTitle(),
                meeting.getMeetingDate(),
                meeting.isPublished(),
                meeting.getBlocks(),
                attendances,
                meeting.getCreatedAt(),
                meeting.getUpdatedAt()
        );
    }
}

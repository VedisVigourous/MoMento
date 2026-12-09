package com.momento.dto;

import com.momento.entity.MeetingAttendance;

import java.time.Instant;
import java.util.UUID;

public record AttendanceResponse(
        UUID userId,
        String userName,
        String email,
        MeetingAttendance.Status status,
        Instant recordedAt
) {
    public static AttendanceResponse from(MeetingAttendance attendance) {
        return new AttendanceResponse(
                attendance.getUser().getId(),
                attendance.getUser().getName(),
                attendance.getUser().getEmail(),
                attendance.getStatus(),
                attendance.getRecordedAt()
        );
    }
}

package com.momento.repository;

import com.momento.entity.MeetingAttendance;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MeetingAttendanceRepository extends JpaRepository<MeetingAttendance, UUID> {

    List<MeetingAttendance> findByMeetingId(UUID meetingId);

    Optional<MeetingAttendance> findByMeetingIdAndUserId(UUID meetingId, UUID userId);
}

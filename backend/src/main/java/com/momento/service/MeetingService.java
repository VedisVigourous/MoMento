package com.momento.service;

import com.momento.dto.AttendanceResponse;
import com.momento.dto.CreateMeetingRequest;
import com.momento.dto.MeetingResponse;
import com.momento.dto.PublicMeetingResponse;
import com.momento.dto.PublishMeetingRequest;
import com.momento.dto.UpdateMeetingRequest;
import com.momento.entity.Community;
import com.momento.entity.Meeting;
import com.momento.entity.MeetingAttendance;
import com.momento.entity.User;
import com.momento.exception.BadRequestException;
import com.momento.exception.ResourceNotFoundException;
import com.momento.repository.MeetingAttendanceRepository;
import com.momento.repository.MeetingRepository;
import com.momento.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MeetingService {

    private final MeetingRepository meetingRepository;
    private final MeetingAttendanceRepository meetingAttendanceRepository;
    private final UserRepository userRepository;
    private final CommunityService communityService;
    private final UserService userService;

    @Transactional
    public MeetingResponse createMeeting(UUID communityId, CreateMeetingRequest request) {
        Community community = communityService.getCommunityOrThrow(communityId);
        User creator = userService.resolveOrCreateUser(
                request.createdById(),
                request.creatorEmail(),
                request.creatorName()
        );

        List<Map<String, Object>> blocks = request.blocks() != null ? request.blocks() : new ArrayList<>();

        Meeting meeting = meetingRepository.save(Meeting.builder()
                .community(community)
                .createdBy(creator)
                .title(request.title().trim())
                .meetingDate(request.meetingDate())
                .isPublished(Boolean.TRUE.equals(request.isPublished()))
                .blocks(blocks)
                .build());

        syncAttendanceFromBlocks(meeting, blocks);
        return toMeetingResponse(meeting);
    }

    @Transactional
    public MeetingResponse updateMeeting(UUID communityId, UUID meetingId, UpdateMeetingRequest request) {
        Meeting meeting = getMeetingOrThrow(communityId, meetingId);
        meeting.setTitle(request.title().trim());
        meeting.setMeetingDate(request.meetingDate());
        if (request.isPublished() != null) {
            meeting.setPublished(request.isPublished());
        }
        if (request.blocks() != null) {
            meeting.setBlocks(request.blocks());
            syncAttendanceFromBlocks(meeting, request.blocks());
        }

        Meeting saved = meetingRepository.save(meeting);
        return toMeetingResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<MeetingResponse> listMeetings(UUID communityId) {
        communityService.getCommunityOrThrow(communityId);
        return meetingRepository.findByCommunityIdOrderByMeetingDateDesc(communityId).stream()
                .map(this::toMeetingResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public MeetingResponse getMeeting(UUID communityId, UUID meetingId) {
        return toMeetingResponse(getMeetingOrThrow(communityId, meetingId));
    }

    @Transactional
    public MeetingResponse togglePublish(UUID communityId, UUID meetingId, PublishMeetingRequest request) {
        Meeting meeting = getMeetingOrThrow(communityId, meetingId);
        meeting.setPublished(request.isPublished());
        return toMeetingResponse(meetingRepository.save(meeting));
    }

    @Transactional(readOnly = true)
    public List<PublicMeetingResponse> listPublishedMeetings(UUID communityId) {
        return meetingRepository.findByCommunityIdAndIsPublishedTrueOrderByMeetingDateDesc(communityId).stream()
                .map(PublicMeetingResponse::from)
                .toList();
    }

    private Meeting getMeetingOrThrow(UUID communityId, UUID meetingId) {
        return meetingRepository.findByIdAndCommunityId(meetingId, communityId)
                .orElseThrow(() -> new ResourceNotFoundException("Meeting not found with id: " + meetingId));
    }

    private MeetingResponse toMeetingResponse(Meeting meeting) {
        List<AttendanceResponse> attendances = meetingAttendanceRepository.findByMeetingId(meeting.getId()).stream()
                .map(AttendanceResponse::from)
                .toList();
        return MeetingResponse.from(meeting, attendances);
    }

    private void syncAttendanceFromBlocks(Meeting meeting, List<Map<String, Object>> blocks) {
        if (blocks == null || blocks.isEmpty()) {
            return;
        }
        for (Map<String, Object> block : blocks) {
            if (block == null || !"attendance".equals(block.get("type"))) {
                continue;
            }
            Object propsObj = block.get("props");
            if (!(propsObj instanceof Map<?, ?> props)) {
                continue;
            }
            Object attendeesObj = props.get("attendees");
            if (!(attendeesObj instanceof List<?> attendees) || attendees.isEmpty()) {
                continue;
            }
            for (Object entryObj : attendees) {
                if (!(entryObj instanceof Map<?, ?> entry)) {
                    continue;
                }
                upsertAttendanceEntry(meeting, entry);
            }
        }
    }

    private void upsertAttendanceEntry(Meeting meeting, Map<?, ?> entry) {
        Object userIdRaw = entry.get("userId");
        if (userIdRaw == null || userIdRaw.toString().isBlank()) {
            return;
        }

        UUID userId;
        try {
            userId = UUID.fromString(userIdRaw.toString().trim());
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("Invalid userId in attendance block: " + userIdRaw);
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found for attendance userId: " + userId));

        MeetingAttendance.Status status = parseStatus(entry.get("status"));

        MeetingAttendance attendance = meetingAttendanceRepository
                .findByMeetingIdAndUserId(meeting.getId(), user.getId())
                .orElseGet(() -> MeetingAttendance.builder()
                        .meeting(meeting)
                        .user(user)
                        .build());
        attendance.setStatus(status);
        meetingAttendanceRepository.save(attendance);
    }

    private MeetingAttendance.Status parseStatus(Object statusRaw) {
        if (statusRaw == null || statusRaw.toString().isBlank()) {
            return MeetingAttendance.Status.PRESENT;
        }
        try {
            return MeetingAttendance.Status.valueOf(statusRaw.toString().trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("Invalid attendance status: " + statusRaw);
        }
    }
}

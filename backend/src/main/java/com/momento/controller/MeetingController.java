package com.momento.controller;

import com.momento.dto.CreateMeetingRequest;
import com.momento.dto.MeetingResponse;
import com.momento.dto.PublishMeetingRequest;
import com.momento.dto.UpdateMeetingRequest;
import com.momento.service.MeetingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/communities/{communityId}/meetings")
@RequiredArgsConstructor
public class MeetingController {

    private final MeetingService meetingService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MeetingResponse createMeeting(
            @PathVariable UUID communityId,
            @Valid @RequestBody CreateMeetingRequest request
    ) {
        return meetingService.createMeeting(communityId, request);
    }

    @GetMapping
    public List<MeetingResponse> listMeetings(@PathVariable UUID communityId) {
        return meetingService.listMeetings(communityId);
    }

    @GetMapping("/{meetingId}")
    public MeetingResponse getMeeting(@PathVariable UUID communityId, @PathVariable UUID meetingId) {
        return meetingService.getMeeting(communityId, meetingId);
    }

    @PutMapping("/{meetingId}")
    public MeetingResponse updateMeeting(
            @PathVariable UUID communityId,
            @PathVariable UUID meetingId,
            @Valid @RequestBody UpdateMeetingRequest request
    ) {
        return meetingService.updateMeeting(communityId, meetingId, request);
    }

    @PatchMapping("/{meetingId}/publish")
    public MeetingResponse togglePublish(
            @PathVariable UUID communityId,
            @PathVariable UUID meetingId,
            @Valid @RequestBody PublishMeetingRequest request
    ) {
        return meetingService.togglePublish(communityId, meetingId, request);
    }
}

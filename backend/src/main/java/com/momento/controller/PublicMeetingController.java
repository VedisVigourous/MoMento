package com.momento.controller;

import com.momento.dto.PublicMeetingResponse;
import com.momento.entity.Community;
import com.momento.service.CommunityService;
import com.momento.service.MeetingService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/public/meetings")
@RequiredArgsConstructor
public class PublicMeetingController {

    private final CommunityService communityService;
    private final MeetingService meetingService;

    @GetMapping
    public List<PublicMeetingResponse> listPublishedMeetings(
            @RequestHeader(value = "X-API-Key", required = false) String apiKey
    ) {
        Community community = communityService.resolveCommunityByApiKey(apiKey);
        return meetingService.listPublishedMeetings(community.getId());
    }
}

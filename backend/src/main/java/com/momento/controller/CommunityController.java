package com.momento.controller;

import com.momento.dto.ApiKeyCreatedResponse;
import com.momento.dto.ApiKeyResponse;
import com.momento.dto.CommunityResponse;
import com.momento.dto.CreateApiKeyRequest;
import com.momento.dto.CreateCommunityRequest;
import com.momento.service.CommunityService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/communities")
@RequiredArgsConstructor
public class CommunityController {

    private final CommunityService communityService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CommunityResponse createCommunity(@Valid @RequestBody CreateCommunityRequest request) {
        return communityService.createCommunity(request);
    }

    @PostMapping("/{communityId}/api-keys")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiKeyCreatedResponse generateApiKey(
            @PathVariable UUID communityId,
            @Valid @RequestBody CreateApiKeyRequest request
    ) {
        return communityService.generateApiKey(communityId, request);
    }

    @GetMapping("/{communityId}/api-keys")
    public List<ApiKeyResponse> listApiKeys(@PathVariable UUID communityId) {
        return communityService.listApiKeys(communityId);
    }

    @DeleteMapping("/{communityId}/api-keys/{keyId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void revokeApiKey(@PathVariable UUID communityId, @PathVariable UUID keyId) {
        communityService.revokeApiKey(communityId, keyId);
    }
}

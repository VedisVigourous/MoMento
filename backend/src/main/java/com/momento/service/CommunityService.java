package com.momento.service;

import com.momento.dto.ApiKeyCreatedResponse;
import com.momento.dto.ApiKeyResponse;
import com.momento.dto.CommunityResponse;
import com.momento.dto.CreateApiKeyRequest;
import com.momento.dto.CreateCommunityRequest;
import com.momento.entity.ApiKey;
import com.momento.entity.Community;
import com.momento.entity.CommunityMember;
import com.momento.entity.User;
import com.momento.exception.ConflictException;
import com.momento.exception.ResourceNotFoundException;
import com.momento.exception.UnauthorizedException;
import com.momento.repository.ApiKeyRepository;
import com.momento.repository.CommunityMemberRepository;
import com.momento.repository.CommunityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CommunityService {

    private static final String KEY_PREFIX = "mom_live_";
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final CommunityRepository communityRepository;
    private final CommunityMemberRepository communityMemberRepository;
    private final ApiKeyRepository apiKeyRepository;
    private final UserService userService;

    @Transactional
    public CommunityResponse createCommunity(CreateCommunityRequest request) {
        String normalizedSlug = request.slug().trim().toLowerCase();
        if (communityRepository.existsBySlug(normalizedSlug)) {
            throw new ConflictException("Community with slug '" + normalizedSlug + "' already exists");
        }

        User creator = userService.resolveOrCreateUser(
                request.creatorId(),
                request.creatorEmail(),
                request.creatorName()
        );

        Community community = communityRepository.save(Community.builder()
                .name(request.name().trim())
                .slug(normalizedSlug)
                .description(request.description())
                .build());

        communityMemberRepository.save(CommunityMember.builder()
                .community(community)
                .user(creator)
                .role(CommunityMember.Role.ADMIN)
                .build());

        return CommunityResponse.from(community);
    }

    @Transactional
    public ApiKeyCreatedResponse generateApiKey(UUID communityId, CreateApiKeyRequest request) {
        Community community = getCommunityOrThrow(communityId);

        String rawKey = generateRawApiKey();
        String keyHash = sha256Hex(rawKey);
        String displayPrefix = rawKey.substring(0, Math.min(12, rawKey.length()));

        ApiKey apiKey = apiKeyRepository.save(ApiKey.builder()
                .community(community)
                .name(request.name().trim())
                .keyHash(keyHash)
                .keyPrefix(displayPrefix)
                .isActive(true)
                .expiresAt(request.expiresAt())
                .build());

        return ApiKeyCreatedResponse.from(apiKey, rawKey);
    }

    @Transactional(readOnly = true)
    public List<ApiKeyResponse> listApiKeys(UUID communityId) {
        getCommunityOrThrow(communityId);
        return apiKeyRepository.findByCommunityId(communityId).stream()
                .map(ApiKeyResponse::from)
                .toList();
    }

    @Transactional
    public void revokeApiKey(UUID communityId, UUID keyId) {
        ApiKey apiKey = apiKeyRepository.findByIdAndCommunityId(keyId, communityId)
                .orElseThrow(() -> new ResourceNotFoundException("API key not found with id: " + keyId));
        apiKey.setActive(false);
        apiKeyRepository.save(apiKey);
    }

    @Transactional
    public Community resolveCommunityByApiKey(String rawKey) {
        if (rawKey == null || rawKey.isBlank()) {
            throw new UnauthorizedException("Missing X-API-Key header");
        }
        String keyHash = sha256Hex(rawKey.trim());
        ApiKey apiKey = apiKeyRepository.findByKeyHashAndIsActiveTrue(keyHash)
                .orElseThrow(() -> new UnauthorizedException("Invalid or revoked API key"));

        if (apiKey.getExpiresAt() != null && apiKey.getExpiresAt().isBefore(Instant.now())) {
            throw new UnauthorizedException("API key has expired");
        }

        apiKey.setLastUsedAt(Instant.now());
        apiKeyRepository.save(apiKey);
        return apiKey.getCommunity();
    }

    @Transactional(readOnly = true)
    public Community getCommunityOrThrow(UUID communityId) {
        return communityRepository.findById(communityId)
                .orElseThrow(() -> new ResourceNotFoundException("Community not found with id: " + communityId));
    }

    private String generateRawApiKey() {
        byte[] randomBytes = new byte[24];
        SECURE_RANDOM.nextBytes(randomBytes);
        return KEY_PREFIX + Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
    }

    private String sha256Hex(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 algorithm unavailable", ex);
        }
    }
}

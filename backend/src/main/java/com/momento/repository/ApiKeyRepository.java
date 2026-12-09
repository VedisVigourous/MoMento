package com.momento.repository;

import com.momento.entity.ApiKey;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ApiKeyRepository extends JpaRepository<ApiKey, UUID> {

    Optional<ApiKey> findByKeyHashAndIsActiveTrue(String keyHash);

    List<ApiKey> findByCommunityId(UUID communityId);

    Optional<ApiKey> findByIdAndCommunityId(UUID id, UUID communityId);
}

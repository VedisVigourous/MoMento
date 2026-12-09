package com.momento.repository;

import com.momento.entity.Meeting;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MeetingRepository extends JpaRepository<Meeting, UUID> {

    List<Meeting> findByCommunityIdOrderByMeetingDateDesc(UUID communityId);

    List<Meeting> findByCommunityIdAndIsPublishedTrueOrderByMeetingDateDesc(UUID communityId);

    Optional<Meeting> findByIdAndCommunityId(UUID id, UUID communityId);
}

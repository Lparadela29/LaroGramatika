package com.larogramatika.repository;

import com.larogramatika.domain.LevelSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface LevelSessionRepository extends JpaRepository<LevelSession, UUID> {

    Optional<LevelSession> findFirstByLearnerIdAndLevelIdAndStatusOrderByStartedAtDesc(
            UUID learnerId, Integer levelId, String status);

    long countByLearnerIdAndLevelIdAndStatus(UUID learnerId, Integer levelId, String status);
}

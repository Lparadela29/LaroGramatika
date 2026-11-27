package com.larogramatika.repository;

import com.larogramatika.domain.LearnerBadge;
import com.larogramatika.domain.LearnerBadgeId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface LearnerBadgeRepository extends JpaRepository<LearnerBadge, LearnerBadgeId> {

    List<LearnerBadge> findByIdLearnerId(UUID learnerId);

    List<LearnerBadge> findByIdLearnerIdAndEarnedAtGreaterThanEqual(UUID learnerId, LocalDateTime since);
}

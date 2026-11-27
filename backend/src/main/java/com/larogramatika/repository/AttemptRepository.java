package com.larogramatika.repository;

import com.larogramatika.domain.Attempt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface AttemptRepository extends JpaRepository<Attempt, UUID> {

    long countBySessionIdAndItemId(UUID sessionId, Integer itemId);

    List<Attempt> findBySessionId(UUID sessionId);

    /** Number of correct answers a learner has given in levels of one activity type (for the Tagabuo badge). */
    @Query(value = """
            SELECT COUNT(*) FROM attempt a
            JOIN level_session s ON s.id = a.session_id
            JOIN level l ON l.id = s.level_id
            WHERE s.learner_id = :learnerId AND l.activity_type = :activityType AND a.is_correct = TRUE
            """, nativeQuery = true)
    long countCorrectByLearnerAndActivity(@Param("learnerId") UUID learnerId, @Param("activityType") String activityType);
}

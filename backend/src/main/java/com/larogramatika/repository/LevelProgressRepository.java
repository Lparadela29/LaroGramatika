package com.larogramatika.repository;

import com.larogramatika.domain.LearnerLevelId;
import com.larogramatika.domain.LevelProgress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface LevelProgressRepository extends JpaRepository<LevelProgress, LearnerLevelId> {

    List<LevelProgress> findByIdLearnerId(UUID learnerId);

    /** Creates the progress row if it is missing; safe when two requests start the same level at once. */
    @Modifying
    @Query(value = "INSERT INTO level_progress (learner_id, level_id) VALUES (:learnerId, :levelId) ON CONFLICT DO NOTHING",
            nativeQuery = true)
    void ensureExists(@Param("learnerId") UUID learnerId, @Param("levelId") int levelId);
}

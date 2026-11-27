package com.larogramatika.repository;

import com.larogramatika.domain.LearnerLevelId;
import com.larogramatika.domain.LevelProgress;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface LevelProgressRepository extends JpaRepository<LevelProgress, LearnerLevelId> {

    List<LevelProgress> findByIdLearnerId(UUID learnerId);
}

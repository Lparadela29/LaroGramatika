package com.larogramatika.repository;

import com.larogramatika.domain.LearnerAvatarItem;
import com.larogramatika.domain.LearnerAvatarItemId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface LearnerAvatarItemRepository extends JpaRepository<LearnerAvatarItem, LearnerAvatarItemId> {

    List<LearnerAvatarItem> findByIdLearnerId(UUID learnerId);
}

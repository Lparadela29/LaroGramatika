package com.larogramatika.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "learner_badge")
@Getter
@Setter
@NoArgsConstructor
public class LearnerBadge {

    @EmbeddedId
    private LearnerBadgeId id;

    @Column(name = "earned_at", nullable = false)
    private LocalDateTime earnedAt = LocalDateTime.now();

    public LearnerBadge(UUID learnerId, Integer badgeId) {
        this.id = new LearnerBadgeId(learnerId, badgeId);
    }
}

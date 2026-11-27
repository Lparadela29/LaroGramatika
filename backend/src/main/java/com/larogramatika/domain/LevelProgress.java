package com.larogramatika.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "level_progress")
@Getter
@Setter
@NoArgsConstructor
public class LevelProgress {

    @EmbeddedId
    private LearnerLevelId id;

    @Column(name = "best_stars", nullable = false)
    private int bestStars;

    @Column(nullable = false)
    private boolean cleared;

    @Column(name = "cleared_at")
    private LocalDateTime clearedAt;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "last_item_ids", nullable = false, columnDefinition = "jsonb")
    private List<Integer> lastItemIds = new ArrayList<>();

    public LevelProgress(UUID learnerId, Integer levelId) {
        this.id = new LearnerLevelId(learnerId, levelId);
    }

    public Integer getLevelId() {
        return id.getLevelId();
    }
}

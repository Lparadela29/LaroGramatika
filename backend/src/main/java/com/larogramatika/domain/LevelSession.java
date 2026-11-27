package com.larogramatika.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "level_session")
@Getter
@Setter
@NoArgsConstructor
public class LevelSession {

    public static final String ACTIVE = "ACTIVE";
    public static final String COMPLETED = "COMPLETED";

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "learner_id", nullable = false)
    private UUID learnerId;

    @Column(name = "level_id", nullable = false)
    private Integer levelId;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "item_ids", nullable = false, columnDefinition = "jsonb")
    private List<Integer> itemIds = new ArrayList<>();

    @Column(name = "current_index", nullable = false)
    private int currentIndex;

    @Column(nullable = false)
    private int lives;

    @Column(nullable = false, length = 12)
    private String status = ACTIVE;

    @Column(name = "first_attempt_accuracy", precision = 5, scale = 2)
    private BigDecimal firstAttemptAccuracy;

    private Integer stars;

    @Column(name = "started_at", nullable = false)
    private LocalDateTime startedAt = LocalDateTime.now();

    @Column(name = "ended_at")
    private LocalDateTime endedAt;

    public boolean isActive() {
        return ACTIVE.equals(status);
    }

    public Integer currentItemId() {
        return currentIndex < itemIds.size() ? itemIds.get(currentIndex) : null;
    }
}

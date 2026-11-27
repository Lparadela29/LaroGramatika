package com.larogramatika.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.UUID;

/** Composite key (learner_id, level_id) for LEVEL_PROGRESS. */
@Embeddable
@Getter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class LearnerLevelId implements Serializable {

    @Column(name = "learner_id")
    private UUID learnerId;

    @Column(name = "level_id")
    private Integer levelId;
}

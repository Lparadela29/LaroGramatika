package com.larogramatika.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.UUID;

@Embeddable
@Getter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class LearnerAvatarItemId implements Serializable {

    @Column(name = "learner_id")
    private UUID learnerId;

    @Column(name = "avatar_item_id")
    private Integer avatarItemId;
}

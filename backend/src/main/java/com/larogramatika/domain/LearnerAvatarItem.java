package com.larogramatika.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "learner_avatar_item")
@Getter
@Setter
@NoArgsConstructor
public class LearnerAvatarItem {

    @EmbeddedId
    private LearnerAvatarItemId id;

    @Column(nullable = false)
    private boolean equipped;

    public LearnerAvatarItem(UUID learnerId, Integer avatarItemId) {
        this.id = new LearnerAvatarItemId(learnerId, avatarItemId);
    }
}

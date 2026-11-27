package com.larogramatika.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "item_event")
@Getter
@Setter
@NoArgsConstructor
public class ItemEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "session_id", nullable = false)
    private UUID sessionId;

    @Column(name = "item_id", nullable = false)
    private Integer itemId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EventType type;

    @Column(name = "lives_after")
    private Integer livesAfter;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public ItemEvent(UUID sessionId, Integer itemId, EventType type, Integer livesAfter) {
        this.sessionId = sessionId;
        this.itemId = itemId;
        this.type = type;
        this.livesAfter = livesAfter;
    }
}

package com.larogramatika.repository;

import com.larogramatika.domain.EventType;
import com.larogramatika.domain.ItemEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.UUID;

public interface ItemEventRepository extends JpaRepository<ItemEvent, UUID> {

    long countBySessionIdAndItemIdAndTypeIn(UUID sessionId, Integer itemId, Collection<EventType> types);

    long countBySessionIdAndType(UUID sessionId, EventType type);

    boolean existsBySessionIdAndTypeIn(UUID sessionId, Collection<EventType> types);

    boolean existsBySessionIdAndItemIdAndType(UUID sessionId, Integer itemId, EventType type);
}

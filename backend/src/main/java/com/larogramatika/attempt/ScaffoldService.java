package com.larogramatika.attempt;

import com.fasterxml.jackson.databind.JsonNode;
import com.larogramatika.domain.*;
import com.larogramatika.repository.ItemEventRepository;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * Automatic scaffold after the 3rd wrong attempt (SRS 5.2). Returns only piece IDs to remove or disable,
 * never which piece is correct.
 */
@Service
public class ScaffoldService {

    private final ItemEventRepository itemEventRepository;

    public ScaffoldService(ItemEventRepository itemEventRepository) {
        this.itemEventRepository = itemEventRepository;
    }

    public List<Integer> createScaffold(LevelSession session, Item item, String activityType, List<AcceptedAnswer> answers) {
        Set<Integer> used = new HashSet<>();
        for (AcceptedAnswer a : answers) {
            collectIds(a.getArrangement(), used);
        }
        List<Integer> remove = new ArrayList<>();
        if (activityType.startsWith("MAZE_")) {
            List<Integer> distractors = new ArrayList<>(item.getPieces().stream()
                    .map(ItemPiece::getId).filter(id -> !used.contains(id)).toList());
            Collections.shuffle(distractors);
            if (distractors.size() > 1) {
                remove.addAll(distractors.subList(1, distractors.size())); // keep correct + 1 distractor
            }
        } else {
            for (ItemPiece p : item.getPieces()) {
                if (!used.contains(p.getId())) {
                    remove.add(p.getId());
                }
            }
        }
        itemEventRepository.save(new ItemEvent(session.getId(), item.getId(), EventType.SCAFFOLD, null));
        return remove;
    }

    /** Collects every piece ID mentioned in an accepted arrangement, except the off-topic sentence. */
    private void collectIds(JsonNode node, Set<Integer> out) {
        if (node == null) {
            return;
        }
        if (node.isObject()) {
            node.fields().forEachRemaining(e -> {
                if (!"offTopic".equals(e.getKey())) {
                    collectIds(e.getValue(), out);
                }
            });
        } else if (node.isArray()) {
            node.forEach(n -> collectIds(n, out));
        } else if (node.isInt()) {
            out.add(node.asInt());
        }
    }
}

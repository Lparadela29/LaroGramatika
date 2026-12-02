package com.larogramatika.level;

import com.larogramatika.domain.Item;
import com.larogramatika.domain.Level;
import com.larogramatika.domain.LevelProgress;
import com.larogramatika.repository.ItemRepository;
import com.larogramatika.repository.LevelProgressRepository;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * Picks a random item set for a level (SRS 2.2), avoiding the items of the learner's most recent
 * attempt when the pool is big enough.
 */
@Service
public class ItemSelectionService {

    private final ItemRepository itemRepository;
    private final LevelProgressRepository levelProgressRepository;

    public ItemSelectionService(ItemRepository itemRepository, LevelProgressRepository levelProgressRepository) {
        this.itemRepository = itemRepository;
        this.levelProgressRepository = levelProgressRepository;
    }

    public List<Item> selectItems(UUID learnerId, Level level) {
        List<Item> pool = new ArrayList<>(itemRepository.findByLevelIdAndActiveTrue(level.getId()));
        int count = Math.min(level.getItemsPerSession(), pool.size());

        LevelProgress progress = levelProgressRepository.findById(
                        new com.larogramatika.domain.LearnerLevelId(learnerId, level.getId()))
                .orElseGet(() -> new LevelProgress(learnerId, level.getId()));
        Set<Integer> lastSet = new HashSet<>(progress.getLastItemIds());

        List<Item> chosen;
        if (pool.stream().anyMatch(ItemSelectionService::isStaged)) {
            chosen = pickStagedSet(pool, lastSet);
        } else {
            List<Item> unused = pool.stream().filter(i -> !lastSet.contains(i.getId())).toList();
            chosen = new ArrayList<>(unused.size() >= count ? unused : pool);
            Collections.shuffle(chosen);
            chosen = new ArrayList<>(chosen.subList(0, count));
        }

        progress.setLastItemIds(chosen.stream().map(Item::getId).toList());
        levelProgressRepository.save(progress);
        return chosen;
    }

    /** Items that belong to a step-by-step set (content {"set": n, "step": k}), e.g. the final challenge. */
    private static boolean isStaged(Item item) {
        return item.getContent() != null && item.getContent().has("set") && item.getContent().has("step");
    }

    /**
     * Staged levels play one whole set (one story) with its steps in order: build sugnay, join them, …,
     * then the paragraph. A set other than the last one played is preferred.
     */
    private static List<Item> pickStagedSet(List<Item> pool, Set<Integer> lastPlayed) {
        Map<Integer, List<Item>> sets = new TreeMap<>();
        for (Item i : pool) {
            if (isStaged(i)) {
                sets.computeIfAbsent(i.getContent().get("set").asInt(), k -> new ArrayList<>()).add(i);
            }
        }
        List<List<Item>> fresh = sets.values().stream()
                .filter(s -> s.stream().noneMatch(i -> lastPlayed.contains(i.getId()))).toList();
        List<List<Item>> candidates = new ArrayList<>(fresh.isEmpty() ? sets.values() : fresh);
        Collections.shuffle(candidates);
        List<Item> set = new ArrayList<>(candidates.get(0));
        set.sort(Comparator.comparingInt(i -> i.getContent().get("step").asInt()));
        return set;
    }
}

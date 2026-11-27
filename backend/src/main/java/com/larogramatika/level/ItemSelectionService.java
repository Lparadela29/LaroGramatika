package com.larogramatika.level;

import com.larogramatika.domain.Item;
import com.larogramatika.domain.LearnerLevelId;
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

        levelProgressRepository.ensureExists(learnerId, level.getId());
        LevelProgress progress = levelProgressRepository.findById(new LearnerLevelId(learnerId, level.getId()))
                .orElseThrow();
        Set<Integer> lastSet = new HashSet<>(progress.getLastItemIds());

        List<Item> unused = pool.stream().filter(i -> !lastSet.contains(i.getId())).toList();
        List<Item> chosen;
        if (unused.size() >= count) {
            chosen = new ArrayList<>(unused);
        } else {
            chosen = new ArrayList<>(pool);
        }
        Collections.shuffle(chosen);
        chosen = new ArrayList<>(chosen.subList(0, count));

        progress.setLastItemIds(chosen.stream().map(Item::getId).toList());
        levelProgressRepository.save(progress);
        return chosen;
    }
}

package com.larogramatika.map;

import com.larogramatika.common.ApiException;
import com.larogramatika.domain.Island;
import com.larogramatika.domain.Level;
import com.larogramatika.domain.LevelProgress;
import com.larogramatika.map.MapDtos.*;
import com.larogramatika.repository.IslandRepository;
import com.larogramatika.repository.LevelProgressRepository;
import com.larogramatika.repository.LevelRepository;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Computes lock states (SRS 2.1): Isla 1 level 1 is always open, each level opens when the previous
 * level is cleared, and each island opens when every level of the previous island is cleared.
 */
@Service
public class ProgressService {

    private final IslandRepository islandRepository;
    private final LevelRepository levelRepository;
    private final LevelProgressRepository levelProgressRepository;

    public ProgressService(IslandRepository islandRepository, LevelRepository levelRepository,
                           LevelProgressRepository levelProgressRepository) {
        this.islandRepository = islandRepository;
        this.levelRepository = levelRepository;
        this.levelProgressRepository = levelProgressRepository;
    }

    public IslandMapResponse getIslandMap(UUID learnerId) {
        Snapshot s = snapshot(learnerId);
        List<IslandDto> islands = s.islands.stream().map(i -> toDto(i, s)).toList();
        int current = islands.stream().filter(IslandDto::unlocked)
                .mapToInt(IslandDto::islandId).reduce((a, b) -> b).orElse(s.islands.get(0).getId());
        return new IslandMapResponse(islands, current);
    }

    public IslandLevelsResponse getLevelPath(UUID learnerId, int islandId) {
        Snapshot s = snapshot(learnerId);
        Island island = s.islands.stream().filter(i -> i.getId() == islandId).findFirst()
                .orElseThrow(() -> ApiException.notFound("Island"));
        IslandDto islandDto = toDto(island, s);
        if (!islandDto.unlocked()) {
            throw ApiException.forbidden("ISLAND_LOCKED", "Tapusin muna ang naunang isla!");
        }
        List<LevelSummaryDto> levels = s.levelsByIsland.get(islandId).stream()
                .map(l -> new LevelSummaryDto(l.getId(), l.getTitle(), l.getOrderNo(), l.getActivityType(),
                        stateOf(l, s), s.bestStars(l.getId())))
                .toList();
        return new IslandLevelsResponse(islandDto, levels);
    }

    public boolean isLevelUnlocked(UUID learnerId, int levelId) {
        Snapshot s = snapshot(learnerId);
        return s.levels.stream().filter(l -> l.getId() == levelId).findFirst()
                .map(l -> stateOf(l, s) != LevelState.LOCKED).orElse(false);
    }

    /** The next level that just became reachable after clearing {@code levelId}, if any. */
    public UnlockInfo nextUnlocked(UUID learnerId, int levelId) {
        Snapshot s = snapshot(learnerId);
        List<Level> ordered = s.islands.stream().flatMap(i -> s.levelsByIsland.get(i.getId()).stream()).toList();
        for (int idx = 0; idx < ordered.size() - 1; idx++) {
            if (ordered.get(idx).getId() == levelId) {
                Level next = ordered.get(idx + 1);
                if (stateOf(next, s) == LevelState.LOCKED) {
                    return null;
                }
                boolean newIsland = !next.getIsland().getId().equals(ordered.get(idx).getIsland().getId());
                return new UnlockInfo(next.getId(), next.getTitle(),
                        newIsland ? next.getIsland().getId() : null, newIsland ? next.getIsland().getName() : null);
            }
        }
        return null;
    }

    // ------------------------------------------------------------------ helpers

    private IslandDto toDto(Island island, Snapshot s) {
        List<Level> levels = s.levelsByIsland.get(island.getId());
        int earned = levels.stream().mapToInt(l -> s.bestStars(l.getId())).sum();
        boolean cleared = levels.stream().allMatch(l -> s.isCleared(l.getId()));
        return new IslandDto(island.getId(), island.getNumber(), island.getName(), island.getGradingPeriod(),
                isIslandUnlocked(island, s), cleared, earned, levels.size() * 3);
    }

    private boolean isIslandUnlocked(Island island, Snapshot s) {
        int index = -1;
        for (int i = 0; i < s.islands.size(); i++) {
            if (s.islands.get(i).getId().equals(island.getId())) {
                index = i;
            }
        }
        if (index <= 0) {
            return true;
        }
        Island previous = s.islands.get(index - 1);
        return s.levelsByIsland.get(previous.getId()).stream().allMatch(l -> s.isCleared(l.getId()));
    }

    private LevelState stateOf(Level level, Snapshot s) {
        if (s.isCleared(level.getId())) {
            return LevelState.CLEARED;
        }
        if (!isIslandUnlocked(level.getIsland(), s)) {
            return LevelState.LOCKED;
        }
        List<Level> siblings = s.levelsByIsland.get(level.getIsland().getId());
        int pos = siblings.indexOf(level);
        if (pos == 0 || s.isCleared(siblings.get(pos - 1).getId())) {
            return LevelState.AVAILABLE;
        }
        return LevelState.LOCKED;
    }

    private Snapshot snapshot(UUID learnerId) {
        List<Island> islands = islandRepository.findAllByOrderByNumberAsc();
        Map<Integer, List<Level>> byIsland = new LinkedHashMap<>();
        List<Level> all = new ArrayList<>();
        for (Island i : islands) {
            List<Level> levels = levelRepository.findByIslandIdAndActiveTrueOrderByOrderNoAsc(i.getId());
            byIsland.put(i.getId(), levels);
            all.addAll(levels);
        }
        Map<Integer, LevelProgress> progress = levelProgressRepository.findByIdLearnerId(learnerId).stream()
                .collect(Collectors.toMap(LevelProgress::getLevelId, Function.identity()));
        return new Snapshot(islands, byIsland, all, progress);
    }

    private record Snapshot(List<Island> islands, Map<Integer, List<Level>> levelsByIsland,
                            List<Level> levels, Map<Integer, LevelProgress> progress) {
        boolean isCleared(int levelId) {
            LevelProgress p = progress.get(levelId);
            return p != null && p.isCleared();
        }

        int bestStars(int levelId) {
            LevelProgress p = progress.get(levelId);
            return p == null ? 0 : p.getBestStars();
        }
    }
}

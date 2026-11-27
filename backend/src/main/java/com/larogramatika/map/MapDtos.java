package com.larogramatika.map;

import java.util.List;

public final class MapDtos {

    private MapDtos() {
    }

    public enum LevelState { LOCKED, AVAILABLE, CLEARED }

    public record IslandDto(int islandId, int number, String name, String gradingPeriod,
                            boolean unlocked, boolean cleared, int starsEarned, int starsPossible) {
    }

    public record IslandMapResponse(List<IslandDto> islands, int currentIslandId) {
    }

    public record LevelSummaryDto(int levelId, String title, int orderNo, String activityType,
                                  LevelState state, int bestStars) {
    }

    public record IslandLevelsResponse(IslandDto island, List<LevelSummaryDto> levels) {
    }

    public record UnlockInfo(Integer levelId, String levelTitle, Integer islandId, String islandName) {
    }
}

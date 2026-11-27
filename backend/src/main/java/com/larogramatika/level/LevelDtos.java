package com.larogramatika.level;

import com.fasterxml.jackson.databind.JsonNode;

import java.util.List;
import java.util.UUID;

public final class LevelDtos {

    private LevelDtos() {
    }

    public record PieceDto(int id, String text, String role) {
    }

    /** An item as sent to the browser: no answers and no error codes (NFR-S7). */
    public record ItemDto(int itemId, String itemType, String prompt, JsonNode content, List<PieceDto> pieces) {
    }

    public record SessionStartResponse(UUID sessionId, int levelId, int islandId, String levelTitle, String activityType,
                                       int lives, int maxLives, int chaserStepMs, int currentIndex,
                                       List<ItemDto> items) {
    }
}

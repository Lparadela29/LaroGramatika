package com.larogramatika.reward;

import com.larogramatika.map.MapDtos.UnlockInfo;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public final class RewardDtos {

    private RewardDtos() {
    }

    public enum ItemState { LOCKED, UNLOCKED, EQUIPPED }

    public record AvatarItemDto(int itemId, String code, String name, String slot, String image,
                                ItemState state, String badgeNeeded) {
    }

    public record AvatarResponse(String nickname, String avatarCode, List<AvatarItemDto> items) {
    }

    public record BadgeDto(int badgeId, String code, String name, String criteria, boolean earned,
                           LocalDateTime earnedAt, AvatarItemDto unlocksItem) {
    }

    /**
     * accuracy: the star score, correct questions ÷ (correct questions + mistakes), in %.
     * mistakes = wrongAnswers + chaserContacts (times a chaser caught the learner in a maze).
     * livesOut: the level ended because every heart was lost (failed; retake from question 1).
     */
    public record LevelResult(UUID sessionId, int levelId, String levelTitle, int islandId, int stars,
                              double accuracy, int correctFirstTry, int totalItems, boolean cleared,
                              int previousBestStars, List<BadgeDto> newBadges, UnlockInfo unlocked,
                              int correctItems, int mistakes, int wrongAnswers, int chaserContacts,
                              boolean livesOut) {
    }
}

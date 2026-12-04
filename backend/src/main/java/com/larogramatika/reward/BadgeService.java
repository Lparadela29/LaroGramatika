package com.larogramatika.reward;

import com.fasterxml.jackson.databind.JsonNode;
import com.larogramatika.domain.*;
import com.larogramatika.reward.RewardDtos.AvatarItemDto;
import com.larogramatika.reward.RewardDtos.BadgeDto;
import com.larogramatika.reward.RewardDtos.ItemState;
import com.larogramatika.repository.*;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Checks badge rules and unlocks the linked avatar item (SRS 6.1, 6.2). */
@Service
public class BadgeService {

    /** Facts about the level just completed. */
    public record BadgeContext(boolean cleared, boolean usedHint, boolean improvedStars) {
    }

    private final BadgeRepository badgeRepository;
    private final LearnerBadgeRepository learnerBadgeRepository;
    private final LearnerAvatarItemRepository learnerAvatarItemRepository;
    private final AvatarItemRepository avatarItemRepository;
    private final LevelProgressRepository levelProgressRepository;
    private final LevelRepository levelRepository;
    private final AttemptRepository attemptRepository;

    public BadgeService(BadgeRepository badgeRepository, LearnerBadgeRepository learnerBadgeRepository,
                        LearnerAvatarItemRepository learnerAvatarItemRepository, AvatarItemRepository avatarItemRepository,
                        LevelProgressRepository levelProgressRepository, LevelRepository levelRepository,
                        AttemptRepository attemptRepository) {
        this.badgeRepository = badgeRepository;
        this.learnerBadgeRepository = learnerBadgeRepository;
        this.learnerAvatarItemRepository = learnerAvatarItemRepository;
        this.avatarItemRepository = avatarItemRepository;
        this.levelProgressRepository = levelProgressRepository;
        this.levelRepository = levelRepository;
        this.attemptRepository = attemptRepository;
    }

    public List<BadgeDto> checkAndAward(UUID learnerId, BadgeContext ctx) {
        Set<Integer> owned = learnerBadgeRepository.findByIdLearnerId(learnerId).stream()
                .map(b -> b.getId().getBadgeId()).collect(Collectors.toSet());
        Map<Integer, LevelProgress> progress = levelProgressRepository.findByIdLearnerId(learnerId).stream()
                .collect(Collectors.toMap(LevelProgress::getLevelId, Function.identity()));
        List<Level> levels = levelRepository.findByActiveTrue();

        List<BadgeDto> awarded = new ArrayList<>();
        for (Badge badge : badgeRepository.findAllByOrderByIdAsc()) {
            if (owned.contains(badge.getId())) {
                continue;
            }
            if (meetsRule(badge.getCriteriaRule(), learnerId, ctx, progress, levels)) {
                LearnerBadge lb = new LearnerBadge(learnerId, badge.getId());
                learnerBadgeRepository.save(lb);
                LearnerAvatarItemId itemKey = new LearnerAvatarItemId(learnerId, badge.getAvatarItemId());
                if (!learnerAvatarItemRepository.existsById(itemKey)) {
                    learnerAvatarItemRepository.save(new LearnerAvatarItem(learnerId, badge.getAvatarItemId()));
                }
                awarded.add(toDto(badge, true, lb.getEarnedAt()));
            }
        }
        return awarded;
    }

    public List<BadgeDto> listBadges(UUID learnerId) {
        Map<Integer, LearnerBadge> earned = learnerBadgeRepository.findByIdLearnerId(learnerId).stream()
                .collect(Collectors.toMap(b -> b.getId().getBadgeId(), Function.identity()));
        return badgeRepository.findAllByOrderByIdAsc().stream()
                .map(b -> {
                    LearnerBadge lb = earned.get(b.getId());
                    return toDto(b, lb != null, lb == null ? null : lb.getEarnedAt());
                })
                .toList();
    }

    public BadgeDto toDto(Badge b, boolean earned, java.time.LocalDateTime earnedAt) {
        AvatarItem item = avatarItemRepository.findById(b.getAvatarItemId()).orElse(null);
        AvatarItemDto itemDto = item == null ? null : new AvatarItemDto(item.getId(), item.getCode(), item.getName(),
                item.getSlot(), item.getImageUrl(), earned ? ItemState.UNLOCKED : ItemState.LOCKED, b.getName());
        return new BadgeDto(b.getId(), b.getCode(), b.getName(), b.getCriteriaText(), earned, earnedAt, itemDto);
    }

    private boolean meetsRule(JsonNode rule, UUID learnerId, BadgeContext ctx,
                              Map<Integer, LevelProgress> progress, List<Level> levels) {
        String type = rule.path("type").asText();
        return switch (type) {
            case "FIRST_CLEAR" -> progress.values().stream().anyMatch(LevelProgress::isCleared);
            case "CLEAR_ISLAND" -> {
                int island = rule.path("island").asInt();
                List<Level> islandLevels = levels.stream().filter(l -> l.getIsland().getNumber() == island).toList();
                yield !islandLevels.isEmpty() && islandLevels.stream().allMatch(l -> cleared(progress, l));
            }
            case "THREE_STARS" -> progress.values().stream().anyMatch(p -> p.getBestStars() >= 3);
            case "NO_HINT_CLEAR" -> ctx.cleared() && !ctx.usedHint();
            case "IMPROVE_STARS" -> ctx.improvedStars();
            case "BUILD_COUNT" -> attemptRepository.countCorrectByLearnerAndActivity(learnerId, "BUILD_TAMBALAN")
                    >= rule.path("count").asInt(10);
            case "CLEAR_ACTIVITY" -> {
                String activity = rule.path("activity").asText();
                List<Level> matching = levels.stream().filter(l -> activity.equals(l.getActivityType())).toList();
                yield !matching.isEmpty() && matching.stream().allMatch(l -> cleared(progress, l));
            }
            default -> false;
        };
    }

    private static boolean cleared(Map<Integer, LevelProgress> progress, Level level) {
        LevelProgress p = progress.get(level.getId());
        return p != null && p.isCleared();
    }
}

package com.larogramatika.reward;

import com.larogramatika.common.ApiException;
import com.larogramatika.domain.*;
import com.larogramatika.map.MapDtos.UnlockInfo;
import com.larogramatika.map.ProgressService;
import com.larogramatika.repository.*;
import com.larogramatika.reward.BadgeService.BadgeContext;
import com.larogramatika.reward.RewardDtos.BadgeDto;
import com.larogramatika.reward.RewardDtos.LevelResult;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Completes a level (SRS 6.1): first-attempt accuracy (revealed = incorrect), stars, best stars kept,
 * cleared status that unlocks the next level or island, and badges. Lives do not affect stars.
 */
@Service
public class RewardService {

    private static final List<EventType> HELP = List.of(EventType.HINT_1, EventType.HINT_2, EventType.SCAFFOLD, EventType.REVEAL);
    private static final List<EventType> HINTS = List.of(EventType.HINT_1, EventType.HINT_2);

    private final AttemptRepository attemptRepository;
    private final ItemEventRepository itemEventRepository;
    private final LevelProgressRepository levelProgressRepository;
    private final LevelSessionRepository levelSessionRepository;
    private final LevelRepository levelRepository;
    private final LearnerBadgeRepository learnerBadgeRepository;
    private final BadgeRepository badgeRepository;
    private final StarCalculator starCalculator;
    private final BadgeService badgeService;
    private final ProgressService progressService;

    public RewardService(AttemptRepository attemptRepository, ItemEventRepository itemEventRepository,
                         LevelProgressRepository levelProgressRepository, LevelSessionRepository levelSessionRepository,
                         LevelRepository levelRepository, LearnerBadgeRepository learnerBadgeRepository,
                         BadgeRepository badgeRepository, StarCalculator starCalculator,
                         BadgeService badgeService, ProgressService progressService) {
        this.attemptRepository = attemptRepository;
        this.itemEventRepository = itemEventRepository;
        this.levelProgressRepository = levelProgressRepository;
        this.levelSessionRepository = levelSessionRepository;
        this.levelRepository = levelRepository;
        this.learnerBadgeRepository = learnerBadgeRepository;
        this.badgeRepository = badgeRepository;
        this.starCalculator = starCalculator;
        this.badgeService = badgeService;
        this.progressService = progressService;
    }

    /** Called by AttemptService inside its transaction when the last item is answered. */
    public LevelResult completeLevel(LevelSession session, Level level) {
        UUID learnerId = session.getLearnerId();
        int total = session.getItemIds().size();
        int correctFirst = countCorrectFirst(session);
        double accuracy = total == 0 ? 0 : correctFirst * 100.0 / total;
        boolean usedHelp = itemEventRepository.existsBySessionIdAndTypeIn(session.getId(), HELP);
        boolean usedHint = itemEventRepository.existsBySessionIdAndTypeIn(session.getId(), HINTS);
        int stars = starCalculator.calculate(accuracy, usedHelp);
        boolean clearedNow = stars >= 1;
        boolean playedBefore = levelSessionRepository.countByLearnerIdAndLevelIdAndStatus(
                learnerId, level.getId(), LevelSession.COMPLETED) > 0;

        session.setStatus(LevelSession.COMPLETED);
        session.setEndedAt(LocalDateTime.now());
        session.setFirstAttemptAccuracy(BigDecimal.valueOf(accuracy).setScale(2, RoundingMode.HALF_UP));
        session.setStars(stars);
        levelSessionRepository.save(session);

        LevelProgress progress = levelProgressRepository.findById(new LearnerLevelId(learnerId, level.getId()))
                .orElseGet(() -> new LevelProgress(learnerId, level.getId()));
        int previousBest = progress.getBestStars();
        boolean wasCleared = progress.isCleared();
        progress.setBestStars(Math.max(previousBest, stars));
        if (clearedNow && !wasCleared) {
            progress.setCleared(true);
            progress.setClearedAt(LocalDateTime.now());
        }
        levelProgressRepository.saveAndFlush(progress);

        List<BadgeDto> newBadges = badgeService.checkAndAward(learnerId,
                new BadgeContext(clearedNow, usedHint, playedBefore && stars > previousBest));
        UnlockInfo unlocked = clearedNow && !wasCleared ? progressService.nextUnlocked(learnerId, level.getId()) : null;

        return new LevelResult(session.getId(), level.getId(), level.getTitle(), level.getIsland().getId(), stars,
                round(accuracy), correctFirst, total, clearedNow, previousBest, newBadges, unlocked);
    }

    @Transactional(readOnly = true)
    public LevelResult getResults(UUID learnerId, UUID sessionId) {
        LevelSession session = levelSessionRepository.findById(sessionId).orElseThrow(() -> ApiException.notFound("Session"));
        if (!session.getLearnerId().equals(learnerId)) {
            throw ApiException.forbidden("NOT_YOUR_SESSION", "Hindi mo ito session.");
        }
        if (session.isActive()) {
            throw ApiException.conflict("NOT_FINISHED", "Hindi pa tapos ang antas.");
        }
        Level level = levelRepository.findById(session.getLevelId()).orElseThrow(() -> ApiException.notFound("Level"));
        LocalDateTime ended = session.getEndedAt();
        List<BadgeDto> badges = learnerBadgeRepository
                .findByIdLearnerIdAndEarnedAtGreaterThanEqual(learnerId, ended.minusSeconds(10)).stream()
                .filter(lb -> !lb.getEarnedAt().isAfter(ended.plusSeconds(10)))
                .map(lb -> badgeRepository.findById(lb.getId().getBadgeId())
                        .map(b -> badgeService.toDto(b, true, lb.getEarnedAt())).orElse(null))
                .filter(b -> b != null)
                .toList();
        int stars = session.getStars() == null ? 0 : session.getStars();
        double accuracy = session.getFirstAttemptAccuracy() == null ? 0 : session.getFirstAttemptAccuracy().doubleValue();
        return new LevelResult(session.getId(), level.getId(), level.getTitle(), level.getIsland().getId(), stars,
                accuracy, countCorrectFirst(session), session.getItemIds().size(), stars >= 1, 0, badges, null);
    }

    private int countCorrectFirst(LevelSession session) {
        List<Attempt> attempts = attemptRepository.findBySessionId(session.getId());
        int correct = 0;
        for (Integer itemId : session.getItemIds()) {
            boolean firstCorrect = attempts.stream()
                    .anyMatch(a -> a.getItemId().equals(itemId) && a.getAttemptNo() == 1 && a.isCorrect());
            if (firstCorrect) {
                correct++;
            }
        }
        return correct;
    }

    private static double round(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}

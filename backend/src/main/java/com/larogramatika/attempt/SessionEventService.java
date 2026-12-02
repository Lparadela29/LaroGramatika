package com.larogramatika.attempt;

import com.larogramatika.attempt.AttemptDtos.GameEventRequest;
import com.larogramatika.attempt.AttemptDtos.GameEventResponse;
import com.larogramatika.common.ApiException;
import com.larogramatika.domain.EventType;
import com.larogramatika.domain.ItemEvent;
import com.larogramatika.domain.Level;
import com.larogramatika.domain.LevelSession;
import com.larogramatika.repository.ItemEventRepository;
import com.larogramatika.repository.LevelRepository;
import com.larogramatika.repository.LevelSessionRepository;
import com.larogramatika.reward.RewardDtos.LevelResult;
import com.larogramatika.reward.RewardService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Logs chaser contacts and keeps lives in step with the game (SRS 3.1): −1 per contact. At 0 hearts the
 * level is failed (0 stars) and the learner retakes it from question 1. Logged apart from answers so the
 * research accuracy reflects grammar only.
 */
@Service
public class SessionEventService {

    private final LevelSessionRepository sessionRepository;
    private final ItemEventRepository itemEventRepository;
    private final LevelRepository levelRepository;
    private final RewardService rewardService;

    public SessionEventService(LevelSessionRepository sessionRepository, ItemEventRepository itemEventRepository,
                               LevelRepository levelRepository, RewardService rewardService) {
        this.sessionRepository = sessionRepository;
        this.itemEventRepository = itemEventRepository;
        this.levelRepository = levelRepository;
        this.rewardService = rewardService;
    }

    @Transactional
    public GameEventResponse logEvent(UUID learnerId, UUID sessionId, GameEventRequest req) {
        LevelSession session = AttemptService.ownedActiveSession(sessionRepository, learnerId, sessionId);
        if (!"CHASER_CONTACT".equals(req.type())) {
            throw ApiException.badRequest("UNKNOWN_EVENT", "Unknown event type");
        }
        int lives = Math.max(0, session.getLives() - 1);
        itemEventRepository.save(new ItemEvent(sessionId, req.itemId(), EventType.CHASER_CONTACT, lives));
        session.setLives(lives);
        LevelResult failed = null;
        if (lives == 0) {
            itemEventRepository.save(new ItemEvent(sessionId, req.itemId(), EventType.LIVES_OUT, 0));
            Level level = levelRepository.findById(session.getLevelId()).orElseThrow(() -> ApiException.notFound("Level"));
            failed = rewardService.failLevel(session, level);
        }
        sessionRepository.save(session);
        return new GameEventResponse(lives, lives == 0, failed);
    }
}

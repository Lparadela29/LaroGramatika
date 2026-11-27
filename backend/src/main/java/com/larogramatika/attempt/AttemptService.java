package com.larogramatika.attempt;

import com.larogramatika.attempt.AttemptDtos.AttemptRequest;
import com.larogramatika.attempt.AttemptDtos.AttemptResult;
import com.larogramatika.attempt.AttemptDtos.FeedbackResult;
import com.larogramatika.common.ApiException;
import com.larogramatika.domain.Attempt;
import com.larogramatika.domain.Item;
import com.larogramatika.domain.Level;
import com.larogramatika.domain.LevelSession;
import com.larogramatika.repository.AttemptRepository;
import com.larogramatika.repository.ItemRepository;
import com.larogramatika.repository.LevelRepository;
import com.larogramatika.repository.LevelSessionRepository;
import com.larogramatika.reward.RewardDtos.LevelResult;
import com.larogramatika.reward.RewardService;
import com.larogramatika.settings.SettingsService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/** Receives each answer, logs it, updates the session, and completes the level after the last item. */
@Service
public class AttemptService {

    private final LevelSessionRepository sessionRepository;
    private final LevelRepository levelRepository;
    private final ItemRepository itemRepository;
    private final AttemptRepository attemptRepository;
    private final FeedbackEngine feedbackEngine;
    private final RewardService rewardService;
    private final SettingsService settings;

    public AttemptService(LevelSessionRepository sessionRepository, LevelRepository levelRepository,
                          ItemRepository itemRepository, AttemptRepository attemptRepository,
                          FeedbackEngine feedbackEngine, RewardService rewardService, SettingsService settings) {
        this.sessionRepository = sessionRepository;
        this.levelRepository = levelRepository;
        this.itemRepository = itemRepository;
        this.attemptRepository = attemptRepository;
        this.feedbackEngine = feedbackEngine;
        this.rewardService = rewardService;
        this.settings = settings;
    }

    @Transactional
    public AttemptResult submit(UUID learnerId, UUID sessionId, AttemptRequest req) {
        LevelSession session = ownedActiveSession(sessionRepository, learnerId, sessionId);
        if (!req.itemId().equals(session.currentItemId())) {
            throw ApiException.conflict("ITEM_MISMATCH", "Hindi ito ang kasalukuyang tanong.");
        }
        Level level = levelRepository.findById(session.getLevelId()).orElseThrow(() -> ApiException.notFound("Level"));
        Item item = itemRepository.findById(req.itemId()).orElseThrow(() -> ApiException.notFound("Item"));

        FeedbackResult fb = feedbackEngine.evaluate(session, item, level.getActivityType(), req.response());

        Attempt attempt = new Attempt();
        attempt.setSessionId(sessionId);
        attempt.setItemId(item.getId());
        attempt.setAttemptNo(fb.attemptNo());
        attempt.setResponse(req.response());
        attempt.setCorrect(fb.correct());
        attempt.setErrorCode(fb.errorCode());
        attempt.setTimeSpentMs(req.timeSpentMs() == null ? 0 : Math.max(0, req.timeSpentMs()));
        attemptRepository.save(attempt);

        if (fb.correct() && level.isMaze()) {
            session.setLives(Math.min(session.getLives() + 1, settings.getInt(SettingsService.LIVES_MAX)));
        }
        if (fb.correct() || fb.reveal() != null) {
            session.setCurrentIndex(session.getCurrentIndex() + 1);
        }
        LevelResult result = null;
        boolean finished = session.getCurrentIndex() >= session.getItemIds().size();
        if (finished) {
            result = rewardService.completeLevel(session, level);
        }
        sessionRepository.save(session);

        return new AttemptResult(fb.correct(), fb.errorCode(), fb.message(), fb.chosenLabel(), fb.attemptNo(),
                fb.scaffoldRemovePieceIds(), fb.reveal(), session.getLives(), session.getCurrentIndex(),
                finished, result);
    }

    static LevelSession ownedActiveSession(LevelSessionRepository repo, UUID learnerId, UUID sessionId) {
        LevelSession session = repo.findById(sessionId).orElseThrow(() -> ApiException.notFound("Session"));
        if (!session.getLearnerId().equals(learnerId)) {
            throw ApiException.forbidden("NOT_YOUR_SESSION", "Hindi mo ito session.");
        }
        if (!session.isActive()) {
            throw ApiException.conflict("SESSION_DONE", "Tapos na ang antas na ito.");
        }
        return session;
    }
}

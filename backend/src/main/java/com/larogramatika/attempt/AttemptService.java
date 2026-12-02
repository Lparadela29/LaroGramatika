package com.larogramatika.attempt;

import com.larogramatika.attempt.AttemptDtos.AttemptRequest;
import com.larogramatika.attempt.AttemptDtos.AttemptResult;
import com.larogramatika.attempt.AttemptDtos.FeedbackResult;
import com.larogramatika.common.ApiException;
import com.larogramatika.domain.Attempt;
import com.larogramatika.domain.EventType;
import com.larogramatika.domain.Item;
import com.larogramatika.domain.ItemEvent;
import com.larogramatika.domain.Level;
import com.larogramatika.domain.LevelSession;
import com.larogramatika.repository.AttemptRepository;
import com.larogramatika.repository.ItemEventRepository;
import com.larogramatika.repository.ItemRepository;
import com.larogramatika.repository.LevelRepository;
import com.larogramatika.repository.LevelSessionRepository;
import com.larogramatika.reward.RewardDtos.LevelResult;
import com.larogramatika.reward.RewardService;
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
    private final ItemEventRepository itemEventRepository;

    public AttemptService(LevelSessionRepository sessionRepository, LevelRepository levelRepository,
                          ItemRepository itemRepository, AttemptRepository attemptRepository,
                          FeedbackEngine feedbackEngine, RewardService rewardService,
                          ItemEventRepository itemEventRepository) {
        this.sessionRepository = sessionRepository;
        this.levelRepository = levelRepository;
        this.itemRepository = itemRepository;
        this.attemptRepository = attemptRepository;
        this.feedbackEngine = feedbackEngine;
        this.rewardService = rewardService;
        this.itemEventRepository = itemEventRepository;
    }

    @Transactional
    public AttemptResult submit(UUID learnerId, UUID sessionId, AttemptRequest req) {
        LevelSession session = ownedActiveSession(sessionRepository, learnerId, sessionId);
        if (!req.itemId().equals(session.currentItemId())) {
            throw ApiException.conflict("ITEM_MISMATCH", "Hindi ito ang kasalukuyang tanong.");
        }
        Level level = levelRepository.findById(session.getLevelId()).orElseThrow(() -> ApiException.notFound("Level"));
        Item item = itemRepository.findById(req.itemId()).orElseThrow(() -> ApiException.notFound("Item"));

        FeedbackResult fb = feedbackEngine.evaluate(session, item,
                feedbackEngine.activityTypeFor(item, level.getActivityType()), req.response());

        Attempt attempt = new Attempt();
        attempt.setSessionId(sessionId);
        attempt.setItemId(item.getId());
        attempt.setAttemptNo(fb.attemptNo());
        attempt.setResponse(req.response());
        attempt.setCorrect(fb.correct());
        attempt.setErrorCode(fb.errorCode());
        attempt.setTimeSpentMs(req.timeSpentMs() == null ? 0 : Math.max(0, req.timeSpentMs()));
        attemptRepository.save(attempt);

        // Maze hearts: a wrong answer costs one (as does a chaser touch, see SessionEventService).
        // Correct answers no longer give hearts back.
        if (!fb.correct() && level.isMaze()) {
            session.setLives(Math.max(0, session.getLives() - 1));
            if (session.getLives() == 0) {
                itemEventRepository.save(new ItemEvent(sessionId, item.getId(), EventType.LIVES_OUT, 0));
                LevelResult failed = rewardService.failLevel(session, level);
                sessionRepository.save(session);
                // No reveal: the level is over and the learner retakes it from question 1.
                return new AttemptResult(false, fb.errorCode(), fb.message(), fb.chosenLabel(), fb.attemptNo(),
                        null, null, 0, session.getCurrentIndex(), true, failed);
            }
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

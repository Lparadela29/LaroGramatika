package com.larogramatika.attempt;

import com.larogramatika.attempt.AttemptDtos.GameEventRequest;
import com.larogramatika.attempt.AttemptDtos.GameEventResponse;
import com.larogramatika.common.ApiException;
import com.larogramatika.domain.EventType;
import com.larogramatika.domain.ItemEvent;
import com.larogramatika.domain.LevelSession;
import com.larogramatika.repository.ItemEventRepository;
import com.larogramatika.repository.LevelSessionRepository;
import com.larogramatika.settings.SettingsService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Logs chaser contacts and keeps lives in step with the game (SRS 3.1): −1 per contact; at 0 the item
 * restarts with the starting lives. Logged apart from answers so accuracy reflects grammar only.
 */
@Service
public class SessionEventService {

    private final LevelSessionRepository sessionRepository;
    private final ItemEventRepository itemEventRepository;
    private final SettingsService settings;

    public SessionEventService(LevelSessionRepository sessionRepository, ItemEventRepository itemEventRepository,
                               SettingsService settings) {
        this.sessionRepository = sessionRepository;
        this.itemEventRepository = itemEventRepository;
        this.settings = settings;
    }

    @Transactional
    public GameEventResponse logEvent(UUID learnerId, UUID sessionId, GameEventRequest req) {
        LevelSession session = AttemptService.ownedActiveSession(sessionRepository, learnerId, sessionId);
        if (!"CHASER_CONTACT".equals(req.type())) {
            throw ApiException.badRequest("UNKNOWN_EVENT", "Unknown event type");
        }
        int lives = Math.max(0, session.getLives() - 1);
        itemEventRepository.save(new ItemEvent(sessionId, req.itemId(), EventType.CHASER_CONTACT, lives));
        boolean livesOut = lives == 0;
        if (livesOut) {
            lives = settings.getInt(SettingsService.LIVES_START);
            itemEventRepository.save(new ItemEvent(sessionId, req.itemId(), EventType.LIVES_OUT, lives));
        }
        session.setLives(lives);
        sessionRepository.save(session);
        return new GameEventResponse(lives, livesOut);
    }
}

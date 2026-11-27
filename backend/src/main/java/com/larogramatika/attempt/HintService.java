package com.larogramatika.attempt;

import com.larogramatika.attempt.AttemptDtos.HintResponse;
import com.larogramatika.common.ApiException;
import com.larogramatika.domain.EventType;
import com.larogramatika.domain.ItemEvent;
import com.larogramatika.domain.LevelSession;
import com.larogramatika.repository.HintRepository;
import com.larogramatika.repository.ItemEventRepository;
import com.larogramatika.repository.LevelSessionRepository;
import com.larogramatika.settings.SettingsService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/** Graduated hints, at most two per item, never revealing the answer (SRS 5.2). */
@Service
public class HintService {

    private final LevelSessionRepository sessionRepository;
    private final HintRepository hintRepository;
    private final ItemEventRepository itemEventRepository;
    private final SettingsService settings;

    public HintService(LevelSessionRepository sessionRepository, HintRepository hintRepository,
                       ItemEventRepository itemEventRepository, SettingsService settings) {
        this.sessionRepository = sessionRepository;
        this.hintRepository = hintRepository;
        this.itemEventRepository = itemEventRepository;
        this.settings = settings;
    }

    @Transactional
    public HintResponse nextHint(UUID learnerId, UUID sessionId, int itemId) {
        LevelSession session = AttemptService.ownedActiveSession(sessionRepository, learnerId, sessionId);
        if (session.currentItemId() == null || session.currentItemId() != itemId) {
            throw ApiException.conflict("ITEM_MISMATCH", "Hindi ito ang kasalukuyang tanong.");
        }
        int max = settings.getInt(SettingsService.HINTS_MAX);
        int used = (int) itemEventRepository.countBySessionIdAndItemIdAndTypeIn(sessionId, itemId,
                List.of(EventType.HINT_1, EventType.HINT_2));
        if (used >= max) {
            throw ApiException.conflict("NO_MORE_HINTS", "Naubos na ang hint para sa tanong na ito.");
        }
        int level = used + 1;
        String text = hintRepository.findByItemIdAndHintLevel(itemId, level)
                .map(h -> h.getText()).orElse("Basahin muli ang tanong nang dahan-dahan.");
        itemEventRepository.save(new ItemEvent(sessionId, itemId, level == 1 ? EventType.HINT_1 : EventType.HINT_2, null));
        return new HintResponse(level, text, max - level);
    }
}

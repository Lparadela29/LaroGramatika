package com.larogramatika.attempt;

import com.larogramatika.attempt.AttemptDtos.*;
import com.larogramatika.security.CurrentLearner;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/sessions/{sessionId}")
public class AttemptController {

    private final AttemptService attemptService;
    private final SessionEventService sessionEventService;
    private final HintService hintService;

    public AttemptController(AttemptService attemptService, SessionEventService sessionEventService,
                             HintService hintService) {
        this.attemptService = attemptService;
        this.sessionEventService = sessionEventService;
        this.hintService = hintService;
    }

    @PostMapping("/attempts")
    public AttemptResult submitAttempt(@PathVariable UUID sessionId, @Valid @RequestBody AttemptRequest req) {
        return attemptService.submit(CurrentLearner.id(), sessionId, req);
    }

    @PostMapping("/events")
    public GameEventResponse logEvent(@PathVariable UUID sessionId, @Valid @RequestBody GameEventRequest req) {
        return sessionEventService.logEvent(CurrentLearner.id(), sessionId, req);
    }

    @PostMapping("/items/{itemId}/hints")
    public HintResponse requestHint(@PathVariable UUID sessionId, @PathVariable int itemId) {
        return hintService.nextHint(CurrentLearner.id(), sessionId, itemId);
    }
}

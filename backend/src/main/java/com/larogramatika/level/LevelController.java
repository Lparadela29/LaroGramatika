package com.larogramatika.level;

import com.larogramatika.level.LevelDtos.SessionStartResponse;
import com.larogramatika.security.CurrentLearner;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/levels")
public class LevelController {

    private final SessionService sessionService;

    public LevelController(SessionService sessionService) {
        this.sessionService = sessionService;
    }

    @PostMapping("/{levelId}/sessions")
    public SessionStartResponse startSession(@PathVariable int levelId) {
        return sessionService.start(CurrentLearner.id(), levelId);
    }
}

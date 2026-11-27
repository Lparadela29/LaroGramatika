package com.larogramatika.level;

import com.larogramatika.level.LevelDtos.LevelIntroResponse;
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

    @GetMapping("/{levelId}/intro")
    public LevelIntroResponse getIntro(@PathVariable int levelId) {
        return sessionService.getIntro(CurrentLearner.id(), levelId);
    }

    @PostMapping("/{levelId}/sessions")
    public SessionStartResponse startSession(@PathVariable int levelId) {
        return sessionService.startOrResume(CurrentLearner.id(), levelId);
    }
}

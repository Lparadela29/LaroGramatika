package com.larogramatika.map;

import com.larogramatika.map.MapDtos.IslandLevelsResponse;
import com.larogramatika.map.MapDtos.IslandMapResponse;
import com.larogramatika.security.CurrentLearner;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class MapController {

    private final ProgressService progressService;

    public MapController(ProgressService progressService) {
        this.progressService = progressService;
    }

    @GetMapping("/map")
    public IslandMapResponse getMap() {
        return progressService.getIslandMap(CurrentLearner.id());
    }

    @GetMapping("/islands/{islandId}/levels")
    public IslandLevelsResponse getLevels(@PathVariable int islandId) {
        return progressService.getLevelPath(CurrentLearner.id(), islandId);
    }
}

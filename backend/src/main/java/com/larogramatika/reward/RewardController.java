package com.larogramatika.reward;

import com.larogramatika.reward.RewardDtos.AvatarResponse;
import com.larogramatika.reward.RewardDtos.BadgeDto;
import com.larogramatika.reward.RewardDtos.LevelResult;
import com.larogramatika.security.CurrentLearner;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class RewardController {

    private final AvatarService avatarService;
    private final BadgeService badgeService;
    private final RewardService rewardService;

    public RewardController(AvatarService avatarService, BadgeService badgeService, RewardService rewardService) {
        this.avatarService = avatarService;
        this.badgeService = badgeService;
        this.rewardService = rewardService;
    }

    @GetMapping("/avatar")
    public AvatarResponse getAvatar() {
        return avatarService.getAvatar(CurrentLearner.id());
    }

    @PutMapping("/avatar/items/{itemId}")
    public AvatarResponse toggleItem(@PathVariable int itemId) {
        return avatarService.toggleItem(CurrentLearner.id(), itemId);
    }

    @GetMapping("/badges")
    public List<BadgeDto> getBadges() {
        return badgeService.listBadges(CurrentLearner.id());
    }

    @GetMapping("/sessions/{sessionId}/results")
    public LevelResult getResults(@PathVariable UUID sessionId) {
        return rewardService.getResults(CurrentLearner.id(), sessionId);
    }
}

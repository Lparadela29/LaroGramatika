package com.larogramatika.reward;

import com.larogramatika.common.ApiException;
import com.larogramatika.domain.*;
import com.larogramatika.repository.*;
import com.larogramatika.reward.RewardDtos.AvatarItemDto;
import com.larogramatika.reward.RewardDtos.AvatarResponse;
import com.larogramatika.reward.RewardDtos.ItemState;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Avatar items: equip or remove, one item per slot (SRS 6.2). */
@Service
public class AvatarService {

    private final LearnerRepository learnerRepository;
    private final AvatarItemRepository avatarItemRepository;
    private final LearnerAvatarItemRepository learnerAvatarItemRepository;
    private final BadgeRepository badgeRepository;

    public AvatarService(LearnerRepository learnerRepository, AvatarItemRepository avatarItemRepository,
                         LearnerAvatarItemRepository learnerAvatarItemRepository, BadgeRepository badgeRepository) {
        this.learnerRepository = learnerRepository;
        this.avatarItemRepository = avatarItemRepository;
        this.learnerAvatarItemRepository = learnerAvatarItemRepository;
        this.badgeRepository = badgeRepository;
    }

    public AvatarResponse getAvatar(UUID learnerId) {
        Learner learner = learnerRepository.findById(learnerId).orElseThrow(() -> ApiException.notFound("Learner"));
        Map<Integer, LearnerAvatarItem> owned = learnerAvatarItemRepository.findByIdLearnerId(learnerId).stream()
                .collect(Collectors.toMap(o -> o.getId().getAvatarItemId(), Function.identity()));
        Map<Integer, String> badgeByItem = badgeRepository.findAllByOrderByIdAsc().stream()
                .collect(Collectors.toMap(Badge::getAvatarItemId, Badge::getName));
        var items = avatarItemRepository.findAllByOrderByIdAsc().stream().map(item -> {
            LearnerAvatarItem o = owned.get(item.getId());
            ItemState state = o == null ? ItemState.LOCKED : o.isEquipped() ? ItemState.EQUIPPED : ItemState.UNLOCKED;
            return new AvatarItemDto(item.getId(), item.getCode(), item.getName(), item.getSlot(), item.getImageUrl(),
                    state, badgeByItem.get(item.getId()));
        }).toList();
        return new AvatarResponse(learner.getNickname(), learner.getAvatarCode(), items);
    }

    @Transactional
    public AvatarResponse toggleItem(UUID learnerId, int itemId) {
        LearnerAvatarItem target = learnerAvatarItemRepository.findById(new LearnerAvatarItemId(learnerId, itemId))
                .orElseThrow(() -> ApiException.forbidden("ITEM_LOCKED", "Hindi pa bukas ang gamit na ito."));
        if (target.isEquipped()) {
            target.setEquipped(false);
        } else {
            AvatarItem item = avatarItemRepository.findById(itemId).orElseThrow(() -> ApiException.notFound("Item"));
            for (LearnerAvatarItem other : learnerAvatarItemRepository.findByIdLearnerId(learnerId)) {
                if (other.isEquipped()) {
                    String otherSlot = avatarItemRepository.findById(other.getId().getAvatarItemId())
                            .map(AvatarItem::getSlot).orElse("");
                    if (otherSlot.equals(item.getSlot())) {
                        other.setEquipped(false);
                        learnerAvatarItemRepository.save(other);
                    }
                }
            }
            target.setEquipped(true);
        }
        learnerAvatarItemRepository.save(target);
        return getAvatar(learnerId);
    }
}

package com.larogramatika.level;

import com.larogramatika.common.ApiException;
import com.larogramatika.domain.Item;
import com.larogramatika.domain.Level;
import com.larogramatika.domain.LevelSession;
import com.larogramatika.level.LevelDtos.ItemDto;
import com.larogramatika.level.LevelDtos.SessionStartResponse;
import com.larogramatika.map.ProgressService;
import com.larogramatika.repository.ItemRepository;
import com.larogramatika.repository.LevelRepository;
import com.larogramatika.repository.LevelSessionRepository;
import com.larogramatika.settings.SettingsService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Starts a level session. MVP: every start is a fresh session (no resuming an unfinished one). */
@Service
public class SessionService {

    private final LevelRepository levelRepository;
    private final LevelSessionRepository sessionRepository;
    private final ItemRepository itemRepository;
    private final ProgressService progressService;
    private final ItemSelectionService itemSelectionService;
    private final ItemMapper itemMapper;
    private final SettingsService settings;

    public SessionService(LevelRepository levelRepository, LevelSessionRepository sessionRepository,
                          ItemRepository itemRepository,
                          ProgressService progressService, ItemSelectionService itemSelectionService,
                          ItemMapper itemMapper, SettingsService settings) {
        this.levelRepository = levelRepository;
        this.sessionRepository = sessionRepository;
        this.itemRepository = itemRepository;
        this.progressService = progressService;
        this.itemSelectionService = itemSelectionService;
        this.itemMapper = itemMapper;
        this.settings = settings;
    }

    @Transactional
    public SessionStartResponse start(UUID learnerId, int levelId) {
        Level level = loadUnlocked(learnerId, levelId);
        List<Item> items = itemSelectionService.selectItems(learnerId, level);
        if (items.isEmpty()) {
            throw ApiException.conflict("NO_ITEMS", "Wala pang tanong sa antas na ito.");
        }
        LevelSession session = new LevelSession();
        session.setLearnerId(learnerId);
        session.setLevelId(levelId);
        session.setItemIds(items.stream().map(Item::getId).toList());
        session.setLives(settings.getInt(SettingsService.LIVES_START));
        sessionRepository.save(session);
        return toResponse(session, level);
    }

    public SessionStartResponse toResponse(LevelSession session, Level level) {
        Map<Integer, Item> byId = itemRepository.findByIdIn(session.getItemIds()).stream()
                .collect(Collectors.toMap(Item::getId, Function.identity()));
        List<ItemDto> items = session.getItemIds().stream().map(byId::get).filter(Objects::nonNull)
                .map(itemMapper::toDto).toList();
        return new SessionStartResponse(session.getId(), level.getId(), level.getIsland().getId(), level.getTitle(), level.getActivityType(),
                session.getLives(), settings.getInt(SettingsService.LIVES_MAX),
                settings.getInt(SettingsService.CHASER_STEP_MS), session.getCurrentIndex(), items);
    }

    private Level loadUnlocked(UUID learnerId, int levelId) {
        Level level = levelRepository.findById(levelId).orElseThrow(() -> ApiException.notFound("Level"));
        // Checked on the server too, so a locked level cannot be opened by changing the URL.
        if (!progressService.isLevelUnlocked(learnerId, levelId)) {
            throw ApiException.forbidden("LEVEL_LOCKED", "Tapusin muna ang naunang antas!");
        }
        return level;
    }
}

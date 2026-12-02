package com.larogramatika.level;

import com.larogramatika.common.ApiException;
import com.larogramatika.domain.Item;
import com.larogramatika.domain.LearnerLevelId;
import com.larogramatika.domain.Level;
import com.larogramatika.domain.LevelSession;
import com.larogramatika.level.LevelDtos.ItemDto;
import com.larogramatika.level.LevelDtos.LevelIntroResponse;
import com.larogramatika.level.LevelDtos.SessionStartResponse;
import com.larogramatika.map.ProgressService;
import com.larogramatika.repository.ItemRepository;
import com.larogramatika.repository.LevelProgressRepository;
import com.larogramatika.repository.LevelRepository;
import com.larogramatika.repository.LevelSessionRepository;
import com.larogramatika.settings.SettingsService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Concept introduction and starting or resuming a level session (SRS 2.2). */
@Service
public class SessionService {

    private final LevelRepository levelRepository;
    private final LevelSessionRepository sessionRepository;
    private final LevelProgressRepository progressRepository;
    private final ItemRepository itemRepository;
    private final ProgressService progressService;
    private final ItemSelectionService itemSelectionService;
    private final ItemMapper itemMapper;
    private final SettingsService settings;

    @PersistenceContext
    private EntityManager entityManager;

    public SessionService(LevelRepository levelRepository, LevelSessionRepository sessionRepository,
                          LevelProgressRepository progressRepository, ItemRepository itemRepository,
                          ProgressService progressService, ItemSelectionService itemSelectionService,
                          ItemMapper itemMapper, SettingsService settings) {
        this.levelRepository = levelRepository;
        this.sessionRepository = sessionRepository;
        this.progressRepository = progressRepository;
        this.itemRepository = itemRepository;
        this.progressService = progressService;
        this.itemSelectionService = itemSelectionService;
        this.itemMapper = itemMapper;
        this.settings = settings;
    }

    public LevelIntroResponse getIntro(UUID learnerId, int levelId) {
        Level level = loadUnlocked(learnerId, levelId);
        boolean clearedBefore = progressRepository.findById(new LearnerLevelId(learnerId, levelId))
                .map(p -> p.isCleared()).orElse(false);
        List<String> screens = Arrays.stream(level.getIntroText().split("\\|")).map(String::trim).toList();
        return new LevelIntroResponse(level.getId(), level.getTitle(), level.getActivityType(),
                level.getIsland().getId(), screens, level.getWorkedExample(), clearedBefore);
    }

    @Transactional
    public SessionStartResponse startOrResume(UUID learnerId, int levelId) {
        // Two start requests can arrive at once (React StrictMode runs the page's load twice in dev;
        // a double tap can do it in production). Without this lock both see "no active session",
        // both insert level_progress for a first-time level, and the second fails on its primary key.
        // The lock is held until this transaction commits, so the second request waits and then
        // resumes the session the first one created.
        lockLearnerLevel(learnerId, levelId);
        Level level = loadUnlocked(learnerId, levelId);
        LevelSession session = sessionRepository
                .findFirstByLearnerIdAndLevelIdAndStatusOrderByStartedAtDesc(learnerId, levelId, LevelSession.ACTIVE)
                .orElse(null);
        if (session == null) {
            List<Item> items = itemSelectionService.selectItems(learnerId, level);
            if (items.isEmpty()) {
                throw ApiException.conflict("NO_ITEMS", "Wala pang tanong sa antas na ito.");
            }
            session = new LevelSession();
            session.setLearnerId(learnerId);
            session.setLevelId(levelId);
            session.setItemIds(items.stream().map(Item::getId).toList());
            session.setLives(settings.getInt(SettingsService.LIVES_START));
            sessionRepository.save(session);
        }
        return toResponse(session, level);
    }

    public SessionStartResponse toResponse(LevelSession session, Level level) {
        Map<Integer, Item> byId = itemRepository.findByIdIn(session.getItemIds()).stream()
                .collect(Collectors.toMap(Item::getId, Function.identity()));
        List<ItemDto> items = session.getItemIds().stream().map(byId::get).filter(Objects::nonNull)
                .map(itemMapper::toDto).toList();
        return new SessionStartResponse(session.getId(), level.getId(), level.getTitle(), level.getActivityType(),
                // Hearts are never added back, so the bar shows the starting count (3).
                session.getLives(), settings.getInt(SettingsService.LIVES_START),
                settings.getInt(SettingsService.CHASER_STEP_MS), session.getCurrentIndex(), items);
    }

    /** PostgreSQL transaction-scoped advisory lock on (learner, level); released automatically at commit/rollback. */
    private void lockLearnerLevel(UUID learnerId, int levelId) {
        entityManager.createNativeQuery("select 1 from (select pg_advisory_xact_lock(?1, ?2)) as l")
                .setParameter(1, learnerId.hashCode())
                .setParameter(2, levelId)
                .getSingleResult();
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

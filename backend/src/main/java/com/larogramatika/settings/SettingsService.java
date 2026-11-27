package com.larogramatika.settings;

import com.larogramatika.domain.SystemSetting;
import com.larogramatika.repository.SystemSettingRepository;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Reads configurable values from SYSTEM_SETTING (NFR-M2), with safe defaults. */
@Service
public class SettingsService {

    public static final String MASTERY_THRESHOLD = "mastery.threshold";
    public static final String STARS_TWO = "stars.two";
    public static final String LIVES_START = "lives.start";
    public static final String LIVES_MAX = "lives.max";
    public static final String CHASER_STEP_MS = "chaser.stepMs";
    public static final String SCAFFOLD_ATTEMPT = "scaffold.attempt";
    public static final String REVEAL_ATTEMPT = "reveal.attempt";
    public static final String HINTS_MAX = "hints.max";
    public static final String LOGIN_MAX_ATTEMPTS = "login.maxAttempts";
    public static final String LOGIN_LOCK_MINUTES = "login.lockMinutes";
    public static final String RESET_VALID_MINUTES = "reset.validMinutes";
    public static final String VERIFY_VALID_HOURS = "verify.validHours";

    private static final Map<String, Integer> DEFAULTS = Map.ofEntries(
            Map.entry(MASTERY_THRESHOLD, 70), Map.entry(STARS_TWO, 85),
            Map.entry(LIVES_START, 3), Map.entry(LIVES_MAX, 5), Map.entry(CHASER_STEP_MS, 650),
            Map.entry(SCAFFOLD_ATTEMPT, 3), Map.entry(REVEAL_ATTEMPT, 5), Map.entry(HINTS_MAX, 2),
            Map.entry(LOGIN_MAX_ATTEMPTS, 5), Map.entry(LOGIN_LOCK_MINUTES, 5),
            Map.entry(RESET_VALID_MINUTES, 30), Map.entry(VERIFY_VALID_HOURS, 24));

    private final SystemSettingRepository repository;
    private final Map<String, Integer> cache = new ConcurrentHashMap<>();

    public SettingsService(SystemSettingRepository repository) {
        this.repository = repository;
    }

    public int getInt(String key) {
        return cache.computeIfAbsent(key, k -> repository.findById(k)
                .map(SystemSetting::getValue)
                .map(Integer::parseInt)
                .orElse(DEFAULTS.getOrDefault(k, 0)));
    }

    /** Call after changing settings in the database to reload them. */
    public void clearCache() {
        cache.clear();
    }
}

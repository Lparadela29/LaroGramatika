package com.larogramatika.reward;

import com.larogramatika.settings.SettingsService;
import org.springframework.stereotype.Component;

/**
 * Star rules (SRS 6.1): below 70% = 0 (not cleared); at least 70% = 1; at least 85% = 2;
 * at least 85% with no hints = 3. Lives never affect stars. Thresholds are configurable (system_setting).
 */
@Component
public class StarCalculator {

    private final SettingsService settings;

    public StarCalculator(SettingsService settings) {
        this.settings = settings;
    }

    public int calculate(double accuracy, boolean usedHints) {
        if (!isCleared(accuracy)) {
            return 0;
        }
        if (accuracy >= settings.getInt(SettingsService.STARS_TWO)) {
            return usedHints ? 2 : 3;
        }
        return 1;
    }

    public boolean isCleared(double accuracy) {
        return accuracy >= settings.getInt(SettingsService.MASTERY_THRESHOLD);
    }
}

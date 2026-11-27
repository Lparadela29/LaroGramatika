package com.larogramatika.reward;

import com.larogramatika.settings.SettingsService;
import org.springframework.stereotype.Component;

/**
 * Star rules (SRS 6.1): below 70% = 0 (not cleared); at least 70% = 1; at least 85% = 2;
 * at least 85% with no hints, scaffolds, or reveals = 3. Thresholds are configurable (NFR-M2).
 */
@Component
public class StarCalculator {

    private final SettingsService settings;

    public StarCalculator(SettingsService settings) {
        this.settings = settings;
    }

    public int calculate(double accuracy, boolean usedHelp) {
        if (!isCleared(accuracy)) {
            return 0;
        }
        if (accuracy >= settings.getInt(SettingsService.STARS_TWO)) {
            return usedHelp ? 2 : 3;
        }
        return 1;
    }

    public boolean isCleared(double accuracy) {
        return accuracy >= settings.getInt(SettingsService.MASTERY_THRESHOLD);
    }
}

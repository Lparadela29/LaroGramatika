package com.larogramatika.reward;

import com.larogramatika.settings.SettingsService;
import org.springframework.stereotype.Component;

/**
 * Star rules. The score is the share of all answers that were correct: questions answered correctly
 * ÷ every answer given, so every wrong try lowers it (5 questions with 5 wrong tries = 5/10 = 50%).
 * <ul>
 *   <li>below the mastery threshold (70%) = 0 stars, level not cleared</li>
 *   <li>at least 70% = 1 star</li>
 *   <li>at least {@code stars.two} (85%) = 2 stars</li>
 *   <li>100% (no wrong tries) and no hints, scaffolds or reveals = 3 stars</li>
 * </ul>
 * Thresholds are configurable (NFR-M2).
 */
@Component
public class StarCalculator {

    private final SettingsService settings;

    public StarCalculator(SettingsService settings) {
        this.settings = settings;
    }

    public int calculate(double score, boolean usedHelp) {
        if (!isCleared(score)) {
            return 0;
        }
        if (score >= 100.0 && !usedHelp) {
            return 3;
        }
        if (score >= settings.getInt(SettingsService.STARS_TWO)) {
            return 2;
        }
        return 1;
    }

    public boolean isCleared(double score) {
        return score >= settings.getInt(SettingsService.MASTERY_THRESHOLD);
    }
}

package com.larogramatika.reward;

import com.larogramatika.settings.SettingsService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** Star rules from SRS 6.1. */
class StarCalculatorTest {

    private StarCalculator calculator;

    @BeforeEach
    void setUp() {
        SettingsService settings = mock(SettingsService.class);
        when(settings.getInt(SettingsService.MASTERY_THRESHOLD)).thenReturn(70);
        when(settings.getInt(SettingsService.STARS_TWO)).thenReturn(85);
        calculator = new StarCalculator(settings);
    }

    @Test
    void belowMasteryGivesZeroStars() {
        assertEquals(0, calculator.calculate(69.9, false));
    }

    @Test
    void atMasteryGivesOneStar() {
        assertEquals(1, calculator.calculate(70, false));
        assertEquals(1, calculator.calculate(84.9, true));
    }

    @Test
    void highAccuracyWithHelpGivesTwoStars() {
        assertEquals(2, calculator.calculate(90, true));
    }

    @Test
    void highAccuracyWithoutHelpGivesThreeStars() {
        assertEquals(3, calculator.calculate(85, false));
        assertEquals(3, calculator.calculate(100, false));
    }
}

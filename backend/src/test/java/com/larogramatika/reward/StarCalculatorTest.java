package com.larogramatika.reward;

import com.larogramatika.settings.SettingsService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** Star rules: score = correct questions ÷ all answers given. */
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
        // 5 questions, 5 wrong tries: 5 / 10 answers = 50%
        assertEquals(0, calculator.calculate(50, false));
    }

    @Test
    void atMasteryGivesOneStar() {
        assertEquals(1, calculator.calculate(70, false));
        assertEquals(1, calculator.calculate(84.9, true));
    }

    @Test
    void highScoreGivesTwoStars() {
        assertEquals(2, calculator.calculate(85, false));
        assertEquals(2, calculator.calculate(90, true));
    }

    @Test
    void perfectWithHelpGivesTwoStars() {
        assertEquals(2, calculator.calculate(100, true));
    }

    @Test
    void perfectWithoutHelpGivesThreeStars() {
        assertEquals(3, calculator.calculate(100, false));
    }
}

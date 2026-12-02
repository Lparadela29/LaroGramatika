package com.larogramatika.attempt;

import com.larogramatika.domain.Item;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Which evaluator an item is checked with. Regression: maze items are stored as plain "MAZE". */
class ActivityTypeTest {

    private final FeedbackEngine engine = new FeedbackEngine(
            List.of(new MazeEvaluator(), new ConstructionEvaluator(), new ParagraphEvaluator(), new SugnayEvaluator()),
            null, null, null, null, null, null);

    private static Item item(String type) {
        Item i = new Item();
        i.setItemType(type);
        return i;
    }

    @Test
    void mazeItemsUseTheLevelType() {
        assertEquals("MAZE_BAHAGI", engine.activityTypeFor(item("MAZE"), "MAZE_BAHAGI"));
        assertEquals("MAZE_PANANDA", engine.activityTypeFor(item(null), "MAZE_PANANDA"));
    }

    @Test
    void finalChallengeStepsUseTheirOwnType() {
        assertEquals("BUILD_SUGNAY", engine.activityTypeFor(item("BUILD_SUGNAY"), "BUILD_TALATA"));
        assertEquals("BUILD_TAMBALAN", engine.activityTypeFor(item("BUILD_TAMBALAN"), "BUILD_TALATA"));
        assertEquals("BUILD_TALATA", engine.activityTypeFor(item("BUILD_TALATA"), "BUILD_TALATA"));
    }
}

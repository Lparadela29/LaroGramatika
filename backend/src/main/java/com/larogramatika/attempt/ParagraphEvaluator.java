package com.larogramatika.attempt;

import com.fasterxml.jackson.databind.JsonNode;
import com.larogramatika.domain.AcceptedAnswer;
import com.larogramatika.domain.Item;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Short paragraph (SRS 4.2). Checks, in order: off-topic sentence used, marker in wrong position,
 * sentences out of order, wrong pangatnig in the incomplete sentence card.
 */
@Component
public class ParagraphEvaluator implements AnswerEvaluator {

    @Override
    public boolean supports(String activityType) {
        return "BUILD_TALATA".equals(activityType);
    }

    @Override
    public Evaluation evaluate(Item item, List<AcceptedAnswer> answers, JsonNode response) {
        JsonNode expected = answers.get(0).getArrangement();
        JsonNode rows = response.path("rows");
        JsonNode expRows = expected.path("rows");
        int offTopic = expected.path("offTopic").asInt(-1);

        for (JsonNode row : rows) {
            if (row.path("sentence").asInt() == offTopic) {
                return Evaluation.wrong("TALATA_OFF_TOPIC", offTopic);
            }
        }
        for (int i = 0; i < expRows.size(); i++) {
            if (!expRows.get(i).has("marker")) {
                continue; // final challenge: sentences only, no pananda
            }
            int got = i < rows.size() ? rows.get(i).path("marker").asInt(-1) : -1;
            if (got != expRows.get(i).path("marker").asInt()) {
                return Evaluation.wrong("TALATA_MARKER_POSITION", got);
            }
        }
        for (int i = 0; i < expRows.size(); i++) {
            int got = i < rows.size() ? rows.get(i).path("sentence").asInt(-1) : -1;
            if (got != expRows.get(i).path("sentence").asInt()) {
                return Evaluation.wrong("TALATA_ORDER", got);
            }
        }
        // Only older paragraph items have a blank pangatnig to fill; in the staged final challenge the
        // learner has already built every sentence.
        if (!expected.has("missing")) {
            return Evaluation.right();
        }
        int missing = response.path("missing").asInt(-1);
        if (missing != expected.path("missing").asInt()) {
            return Evaluation.wrong("TAMBALAN_WRONG_RELATION", missing);
        }
        return Evaluation.right();
    }
}

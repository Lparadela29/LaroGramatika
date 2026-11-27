package com.larogramatika.attempt;

import com.fasterxml.jackson.databind.JsonNode;
import com.larogramatika.domain.AcceptedAnswer;
import com.larogramatika.domain.Item;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Compound sentence construction (SRS 4.1). Matches any accepted arrangement; otherwise explains why:
 * unrelated clauses, reversed order, or a pangatnig that doesn't fit the relationship.
 */
@Component
public class ConstructionEvaluator implements AnswerEvaluator {

    @Override
    public boolean supports(String activityType) {
        return "BUILD_TAMBALAN".equals(activityType);
    }

    @Override
    public Evaluation evaluate(Item item, List<AcceptedAnswer> answers, JsonNode response) {
        int c1 = response.path("clause1").asInt(-1);
        int m = response.path("marker").asInt(-1);
        int c2 = response.path("clause2").asInt(-1);

        for (AcceptedAnswer a : answers) {
            JsonNode x = a.getArrangement();
            if (x.path("clause1").asInt() == c1 && x.path("marker").asInt() == m && x.path("clause2").asInt() == c2) {
                return Evaluation.right();
            }
        }
        boolean paired = false;
        for (AcceptedAnswer a : answers) {
            JsonNode x = a.getArrangement();
            int a1 = x.path("clause1").asInt();
            int a2 = x.path("clause2").asInt();
            boolean sameSet = (a1 == c1 && a2 == c2) || (a1 == c2 && a2 == c1);
            if (sameSet) {
                paired = true;
                boolean reversed = a1 == c2 && a2 == c1;
                if (reversed && x.path("marker").asInt() == m) {
                    return Evaluation.wrong("TAMBALAN_ORDER", m);
                }
            }
        }
        if (!paired) {
            return Evaluation.wrong("TAMBALAN_UNRELATED", c2);
        }
        return Evaluation.wrong("TAMBALAN_WRONG_RELATION", m);
    }
}

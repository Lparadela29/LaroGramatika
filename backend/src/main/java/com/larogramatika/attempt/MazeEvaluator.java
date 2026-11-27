package com.larogramatika.attempt;

import com.fasterxml.jackson.databind.JsonNode;
import com.larogramatika.domain.AcceptedAnswer;
import com.larogramatika.domain.Item;
import com.larogramatika.domain.ItemPiece;
import org.springframework.stereotype.Component;

import java.util.List;

/** Maze-chase items: correct if the collected chunk is the accepted piece (SRS 3.1). */
@Component
public class MazeEvaluator implements AnswerEvaluator {

    @Override
    public boolean supports(String activityType) {
        return activityType.startsWith("MAZE_");
    }

    @Override
    public Evaluation evaluate(Item item, List<AcceptedAnswer> answers, JsonNode response) {
        int chosen = response.path("pieceId").asInt(-1);
        boolean correct = answers.stream().anyMatch(a -> a.getArrangement().path("pieceId").asInt() == chosen);
        if (correct) {
            return Evaluation.right();
        }
        String code = item.getPieces().stream().filter(p -> p.getId() == chosen)
                .map(ItemPiece::getErrorCode).findFirst().orElse(null);
        return Evaluation.wrong(code, chosen);
    }
}

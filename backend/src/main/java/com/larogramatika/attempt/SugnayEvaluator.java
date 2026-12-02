package com.larogramatika.attempt;

import com.fasterxml.jackson.databind.JsonNode;
import com.larogramatika.domain.AcceptedAnswer;
import com.larogramatika.domain.Item;
import com.larogramatika.domain.ItemPiece;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Building two sugnay from simuno and panaguri (final challenge, step 1 of each sentence).
 * Response: {"sugnay": [{"panaguri": id, "simuno": id}, {"panaguri": id, "simuno": id}]}.
 * The two sugnay may be built in either order. Wrong answers are explained, in order of priority:
 * a piece that is only a fragment, a simuno and panaguri in each other's place, or a simuno that
 * doesn't fit its panaguri.
 */
@Component
public class SugnayEvaluator implements AnswerEvaluator {

    static final String SWAP = "SUGNAY_BAHAGI_SWAP";
    static final String WRONG_PAIR = "SUGNAY_WRONG_PAIR";

    @Override
    public boolean supports(String activityType) {
        return "BUILD_SUGNAY".equals(activityType);
    }

    @Override
    public Evaluation evaluate(Item item, List<AcceptedAnswer> answers, JsonNode response) {
        Set<List<Integer>> given = pairs(response);
        for (AcceptedAnswer a : answers) {
            if (pairs(a.getArrangement()).equals(given)) {
                return Evaluation.right();
            }
        }

        Map<Integer, ItemPiece> pieces = item.getPieces().stream()
                .collect(Collectors.toMap(ItemPiece::getId, Function.identity()));
        // 1. A distractor (a fragment like "ng mga dahon") was used.
        for (List<Integer> pair : given) {
            for (Integer id : pair) {
                ItemPiece p = pieces.get(id);
                if (p != null && p.getErrorCode() != null) {
                    return Evaluation.wrong(p.getErrorCode(), id);
                }
            }
        }
        // 2. A simuno in a panaguri box, or a panaguri in a simuno box.
        for (List<Integer> pair : given) {
            ItemPiece inPanaguri = pieces.get(pair.get(0));
            ItemPiece inSimuno = pieces.get(pair.get(1));
            if (inPanaguri != null && "SIMUNO".equals(inPanaguri.getLabel())) {
                return Evaluation.wrong(SWAP, inPanaguri.getId());
            }
            if (inSimuno != null && "PANAGURI".equals(inSimuno.getLabel())) {
                return Evaluation.wrong(SWAP, inSimuno.getId());
            }
        }
        // 3. Right kinds of pieces, but a simuno doesn't go with its panaguri.
        Integer firstSimuno = given.stream().map(p -> p.get(1)).filter(Objects::nonNull).findFirst().orElse(null);
        return Evaluation.wrong(WRONG_PAIR, firstSimuno);
    }

    /** The built sugnay as an order-free set of [panaguri, simuno] pairs. */
    private static Set<List<Integer>> pairs(JsonNode node) {
        Set<List<Integer>> out = new HashSet<>();
        for (JsonNode s : node.path("sugnay")) {
            out.add(List.of(s.path("panaguri").asInt(-1), s.path("simuno").asInt(-1)));
        }
        return out;
    }
}

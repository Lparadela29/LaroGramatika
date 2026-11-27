package com.larogramatika.attempt;

import com.fasterxml.jackson.databind.JsonNode;
import com.larogramatika.domain.AcceptedAnswer;
import com.larogramatika.domain.Item;

import java.util.List;

/** One evaluator per activity type (Strategy pattern, SDD 4.1). */
public interface AnswerEvaluator {

    boolean supports(String activityType);

    Evaluation evaluate(Item item, List<AcceptedAnswer> answers, JsonNode response);
}

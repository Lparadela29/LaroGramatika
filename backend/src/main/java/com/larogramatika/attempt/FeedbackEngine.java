package com.larogramatika.attempt;

import com.fasterxml.jackson.databind.JsonNode;
import com.larogramatika.attempt.AttemptDtos.FeedbackResult;
import com.larogramatika.common.ApiException;
import com.larogramatika.domain.*;
import com.larogramatika.repository.AcceptedAnswerRepository;
import com.larogramatika.repository.AttemptRepository;
import com.larogramatika.repository.ErrorCodeRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Rule-based evaluation core (MVP). Picks the evaluator for the activity and compares the response with the
 * item's answer keys on the server. A wrong answer is explained with the matched error code's message (or the
 * activity's general reminder), and the learner retries the same item. Deterministic: the same answer to the
 * same item always gets the same result.
 */
@Service
public class FeedbackEngine {

    private final List<AnswerEvaluator> evaluators;
    private final AcceptedAnswerRepository acceptedAnswerRepository;
    private final ErrorCodeRepository errorCodeRepository;
    private final AttemptRepository attemptRepository;

    public FeedbackEngine(List<AnswerEvaluator> evaluators, AcceptedAnswerRepository acceptedAnswerRepository,
                          ErrorCodeRepository errorCodeRepository, AttemptRepository attemptRepository) {
        this.evaluators = evaluators;
        this.acceptedAnswerRepository = acceptedAnswerRepository;
        this.errorCodeRepository = errorCodeRepository;
        this.attemptRepository = attemptRepository;
    }

    public FeedbackResult evaluate(LevelSession session, Item item, String activityType, JsonNode response) {
        int attemptNo = (int) attemptRepository.countBySessionIdAndItemId(session.getId(), item.getId()) + 1;
        List<AcceptedAnswer> answers = acceptedAnswerRepository.findByItemIdOrderByIdAsc(item.getId());
        AnswerEvaluator evaluator = evaluators.stream().filter(e -> e.supports(activityType)).findFirst()
                .orElseThrow(() -> ApiException.badRequest("UNSUPPORTED", "Unsupported activity " + activityType));
        Evaluation eval = evaluator.evaluate(item, answers, response);

        if (eval.correct()) {
            return new FeedbackResult(true, null, "Tama! Magaling!", null, attemptNo);
        }

        ItemPiece chosen = item.getPieces().stream()
                .filter(p -> eval.chosenPieceId() != null && p.getId().equals(eval.chosenPieceId()))
                .findFirst().orElse(null);
        String chosenText = chosen == null ? "" : chosen.getText();
        String chosenLabel = chosen == null ? null : chosen.getLabel();

        ErrorCode code = eval.errorCode() == null ? null : errorCodeRepository.findById(eval.errorCode()).orElse(null);
        if (code == null) {
            code = errorCodeRepository.findFirstByActivityTypeAndGeneralTrue(activityType).orElse(null);
        }
        String message = code == null ? "Subukan ulit!" : code.getMessage()
                .replace("{choice}", chosenText)
                .replace("{label}", chosenLabel == null ? "iba" : chosenLabel);
        String errorCode = code == null ? null : code.getCode();
        return new FeedbackResult(false, errorCode, message, chosenLabel, attemptNo);
    }
}

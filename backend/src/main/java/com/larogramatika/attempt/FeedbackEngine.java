package com.larogramatika.attempt;

import com.fasterxml.jackson.databind.JsonNode;
import com.larogramatika.attempt.AttemptDtos.FeedbackResult;
import com.larogramatika.attempt.AttemptDtos.Reveal;
import com.larogramatika.common.ApiException;
import com.larogramatika.domain.*;
import com.larogramatika.repository.AcceptedAnswerRepository;
import com.larogramatika.repository.AttemptRepository;
import com.larogramatika.repository.ErrorCodeRepository;
import com.larogramatika.repository.ItemEventRepository;
import com.larogramatika.settings.SettingsService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Rule-based evaluation core (SRS 5.1). Picks the evaluator for the activity, explains wrong answers with the
 * matched error code (or a general reminder), triggers the scaffold on the 3rd wrong attempt and reveals the
 * answer on the 5th. Deterministic: the same answer to the same item always gets the same result (NFR-R5).
 */
@Service
public class FeedbackEngine {

    private final List<AnswerEvaluator> evaluators;
    private final AcceptedAnswerRepository acceptedAnswerRepository;
    private final ErrorCodeRepository errorCodeRepository;
    private final AttemptRepository attemptRepository;
    private final ItemEventRepository itemEventRepository;
    private final ScaffoldService scaffoldService;
    private final SettingsService settings;

    public FeedbackEngine(List<AnswerEvaluator> evaluators, AcceptedAnswerRepository acceptedAnswerRepository,
                          ErrorCodeRepository errorCodeRepository, AttemptRepository attemptRepository,
                          ItemEventRepository itemEventRepository, ScaffoldService scaffoldService,
                          SettingsService settings) {
        this.evaluators = evaluators;
        this.acceptedAnswerRepository = acceptedAnswerRepository;
        this.errorCodeRepository = errorCodeRepository;
        this.attemptRepository = attemptRepository;
        this.itemEventRepository = itemEventRepository;
        this.scaffoldService = scaffoldService;
        this.settings = settings;
    }

    /**
     * The activity an item is checked as. The final challenge mixes step types (BUILD_SUGNAY, BUILD_TAMBALAN,
     * BUILD_TALATA), so an item's own type wins when there is an evaluator for it. Other items keep the
     * level's type: maze items are stored as plain "MAZE", while the level says which maze (e.g. MAZE_BAHAGI).
     */
    public String activityTypeFor(Item item, String levelActivityType) {
        String own = item.getItemType();
        if (own != null && evaluators.stream().anyMatch(e -> e.supports(own))) {
            return own;
        }
        return levelActivityType;
    }

    public FeedbackResult evaluate(LevelSession session, Item item, String activityType, JsonNode response) {
        int attemptNo = (int) attemptRepository.countBySessionIdAndItemId(session.getId(), item.getId()) + 1;
        List<AcceptedAnswer> answers = acceptedAnswerRepository.findByItemIdOrderByIdAsc(item.getId());
        AnswerEvaluator evaluator = evaluators.stream().filter(e -> e.supports(activityType)).findFirst()
                .orElseThrow(() -> ApiException.badRequest("UNSUPPORTED", "Unsupported activity " + activityType));
        Evaluation eval = evaluator.evaluate(item, answers, response);

        if (eval.correct()) {
            return new FeedbackResult(true, null, "Tama! Magaling!", null, attemptNo, null, null);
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

        if (attemptNo >= settings.getInt(SettingsService.REVEAL_ATTEMPT)) {
            itemEventRepository.save(new ItemEvent(session.getId(), item.getId(), EventType.REVEAL, null));
            return new FeedbackResult(false, errorCode, message, chosenLabel, attemptNo, null,
                    buildReveal(item, activityType, answers));
        }
        List<Integer> scaffold = null;
        if (attemptNo == settings.getInt(SettingsService.SCAFFOLD_ATTEMPT)) {
            scaffold = scaffoldService.createScaffold(session, item, activityType, answers);
        }
        return new FeedbackResult(false, errorCode, message, chosenLabel, attemptNo, scaffold, null);
    }

    private Reveal buildReveal(Item item, String activityType, List<AcceptedAnswer> answers) {
        AcceptedAnswer first = answers.get(0);
        if (activityType.startsWith("MAZE_")) {
            int correctId = first.getArrangement().path("pieceId").asInt();
            ItemPiece piece = item.getPieces().stream().filter(p -> p.getId() == correctId).findFirst().orElse(null);
            String text = piece == null ? "" : piece.getText();
            String label = piece == null || piece.getLabel() == null ? "" : " = " + piece.getLabel();
            return new Reveal(text + label, first.getExplanation());
        }
        return new Reveal(first.getExplanation(), "Ito ang tamang sagot. Basahin ito nang mabuti.");
    }
}

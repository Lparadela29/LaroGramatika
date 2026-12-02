package com.larogramatika.attempt;

import com.fasterxml.jackson.databind.JsonNode;
import com.larogramatika.reward.RewardDtos.LevelResult;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public final class AttemptDtos {

    private AttemptDtos() {
    }

    /**
     * response shapes:
     * maze:         {"pieceId": 12}
     * construction: {"clause1": 1, "marker": 5, "clause2": 2}
     * paragraph:    {"rows": [{"marker": 7, "sentence": 3}, ...], "missing": 9}
     */
    public record AttemptRequest(@NotNull Integer itemId, @NotNull JsonNode response, Integer timeSpentMs) {
    }

    public record Reveal(String answerText, String explanation) {
    }

    public record FeedbackResult(boolean correct, String errorCode, String message, String chosenLabel,
                                 int attemptNo, List<Integer> scaffoldRemovePieceIds, Reveal reveal) {
    }

    public record AttemptResult(boolean correct, String errorCode, String message, String chosenLabel,
                                int attemptNo, List<Integer> scaffoldRemovePieceIds, Reveal reveal,
                                int lives, int currentIndex, boolean levelFinished, LevelResult levelResult) {
    }

    public record GameEventRequest(@NotNull Integer itemId, @NotNull String type) {
    }

    /** livesOut: every heart is gone and the level is failed; levelResult is then the failed result. */
    public record GameEventResponse(int lives, boolean livesOut, LevelResult levelResult) {
    }

    public record HintResponse(int hintLevel, String text, int hintsRemaining) {
    }
}

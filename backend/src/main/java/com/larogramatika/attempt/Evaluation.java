package com.larogramatika.attempt;

/** Result of checking one answer. chosenPieceId is used to label the learner's choice in feedback. */
public record Evaluation(boolean correct, String errorCode, Integer chosenPieceId) {

    public static Evaluation right() {
        return new Evaluation(true, null, null);
    }

    public static Evaluation wrong(String errorCode, Integer chosenPieceId) {
        return new Evaluation(false, errorCode, chosenPieceId);
    }
}

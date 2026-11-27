package com.larogramatika.auth;

import java.util.List;

/** The preset animal avatars a learner can choose (SRS 1.1). */
public final class AvatarCatalog {

    public static final List<String> CODES = List.of(
            "turtle", "parrot", "monkey", "fish", "butterfly", "frog",
            "cat", "dog", "rabbit", "bear", "lion", "elephant");

    private AvatarCatalog() {
    }

    public static boolean isValid(String code) {
        return code != null && CODES.contains(code);
    }
}

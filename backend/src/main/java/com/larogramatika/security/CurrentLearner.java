package com.larogramatika.security;

import com.larogramatika.common.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.UUID;

/** Helper to get the signed-in learner's ID inside controllers. */
public final class CurrentLearner {

    private CurrentLearner() {
    }

    public static UUID id() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof UUID learnerId)) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", "Mag-sign in muna.");
        }
        return learnerId;
    }
}

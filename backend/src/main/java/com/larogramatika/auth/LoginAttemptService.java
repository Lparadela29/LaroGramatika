package com.larogramatika.auth;

import com.larogramatika.domain.Learner;
import com.larogramatika.repository.LearnerRepository;
import com.larogramatika.settings.SettingsService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;

/** Locks an account for 5 minutes after 5 consecutive failed sign-ins (NFR-S5). */
@Service
public class LoginAttemptService {

    private final LearnerRepository learnerRepository;
    private final SettingsService settings;

    public LoginAttemptService(LearnerRepository learnerRepository, SettingsService settings) {
        this.learnerRepository = learnerRepository;
        this.settings = settings;
    }

    public boolean isLocked(Learner learner) {
        return learner.getLockedUntil() != null && learner.getLockedUntil().isAfter(LocalDateTime.now());
    }

    public long minutesLeft(Learner learner) {
        if (!isLocked(learner)) {
            return 0;
        }
        long seconds = Duration.between(LocalDateTime.now(), learner.getLockedUntil()).getSeconds();
        return Math.max(1, (seconds + 59) / 60);
    }

    /** Saved in its own transaction so the count is kept even though the login request fails. */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void recordFailure(Learner learner) {
        Learner fresh = learnerRepository.findById(learner.getId()).orElse(learner);
        int count = fresh.getFailedLoginCount() + 1;
        if (count >= settings.getInt(SettingsService.LOGIN_MAX_ATTEMPTS)) {
            fresh.setLockedUntil(LocalDateTime.now().plusMinutes(settings.getInt(SettingsService.LOGIN_LOCK_MINUTES)));
            count = 0;
        }
        fresh.setFailedLoginCount(count);
        learnerRepository.save(fresh);
    }

    public void recordSuccess(Learner learner) {
        learner.setFailedLoginCount(0);
        learner.setLockedUntil(null);
        learner.setLastActiveAt(LocalDateTime.now());
        learnerRepository.save(learner);
    }
}

package com.larogramatika.auth;

import com.larogramatika.account.EmailService;
import com.larogramatika.account.EmailTokenService;
import com.larogramatika.auth.AuthDtos.ResetConfirmRequest;
import com.larogramatika.auth.AuthDtos.ResetRequestResponse;
import com.larogramatika.common.ApiException;
import com.larogramatika.domain.Learner;
import com.larogramatika.domain.TokenType;
import com.larogramatika.repository.LearnerRepository;
import com.larogramatika.settings.SettingsService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

/** Password reset through the verified parent email (SRS 1.4). */
@Service
public class PasswordResetService {

    private final LearnerRepository learnerRepository;
    private final EmailTokenService emailTokenService;
    private final EmailService emailService;
    private final LoginAttemptService loginAttemptService;
    private final PasswordEncoder passwordEncoder;
    private final SettingsService settings;
    private final String frontendUrl;

    public PasswordResetService(LearnerRepository learnerRepository, EmailTokenService emailTokenService,
                                EmailService emailService, LoginAttemptService loginAttemptService,
                                PasswordEncoder passwordEncoder, SettingsService settings,
                                @Value("${app.frontend-url}") String frontendUrl) {
        this.learnerRepository = learnerRepository;
        this.emailTokenService = emailTokenService;
        this.emailService = emailService;
        this.loginAttemptService = loginAttemptService;
        this.passwordEncoder = passwordEncoder;
        this.settings = settings;
        this.frontendUrl = frontendUrl.split(",")[0];
    }

    @Transactional
    public ResetRequestResponse requestReset(String nickname) {
        Learner learner = learnerRepository.findByNicknameIgnoreCase(nickname.trim()).orElse(null);
        if (learner == null || learner.getParentEmail() == null || !learner.isEmailVerified()) {
            return new ResetRequestResponse(false);
        }
        emailTokenService.invalidateAll(learner, TokenType.RESET);
        String token = emailTokenService.create(learner, TokenType.RESET,
                LocalDateTime.now().plusMinutes(settings.getInt(SettingsService.RESET_VALID_MINUTES)));
        String link = frontendUrl + "/reset-password?token=" + URLEncoder.encode(token, StandardCharsets.UTF_8);
        emailService.sendPasswordReset(learner.getParentEmail(), learner.getNickname(), link);
        return new ResetRequestResponse(true);
    }

    @Transactional
    public void confirmReset(ResetConfirmRequest req) {
        if (!req.newPassword().equals(req.confirmPassword())) {
            throw ApiException.badRequest("PASSWORD_MISMATCH", "Hindi magkapareho ang password. Subukan ulit.");
        }
        Learner learner = emailTokenService.consume(req.token(), TokenType.RESET);
        learner.setPasswordHash(passwordEncoder.encode(req.newPassword()));
        emailTokenService.invalidateAll(learner, TokenType.RESET);
        loginAttemptService.recordSuccess(learner); // clears any sign-in lock
    }
}

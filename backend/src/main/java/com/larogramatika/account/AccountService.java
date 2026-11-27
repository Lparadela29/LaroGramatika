package com.larogramatika.account;

import com.larogramatika.account.AccountDtos.AccountResponse;
import com.larogramatika.account.AccountDtos.ChangePasswordRequest;
import com.larogramatika.auth.AvatarCatalog;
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
import java.util.UUID;

/** Account settings (SRS 1.3): parent email with verification, password change, avatar change. */
@Service
public class AccountService {

    private final LearnerRepository learnerRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailTokenService emailTokenService;
    private final EmailService emailService;
    private final SettingsService settings;
    private final String frontendUrl;

    public AccountService(LearnerRepository learnerRepository, PasswordEncoder passwordEncoder,
                          EmailTokenService emailTokenService, EmailService emailService,
                          SettingsService settings, @Value("${app.frontend-url}") String frontendUrl) {
        this.learnerRepository = learnerRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailTokenService = emailTokenService;
        this.emailService = emailService;
        this.settings = settings;
        this.frontendUrl = frontendUrl.split(",")[0];
    }

    public AccountResponse getAccount(UUID learnerId) {
        Learner l = load(learnerId);
        return new AccountResponse(l.getNickname(), l.getAvatarCode(), l.getParentEmail(), l.isEmailVerified());
    }

    @Transactional
    public AccountResponse updateEmail(UUID learnerId, String email) {
        Learner learner = load(learnerId);
        learner.setParentEmail(email.trim());
        learner.setEmailVerified(false);
        learnerRepository.save(learner);
        sendVerification(learner);
        return getAccount(learnerId);
    }

    @Transactional
    public void resendVerification(UUID learnerId) {
        Learner learner = load(learnerId);
        if (learner.getParentEmail() == null) {
            throw ApiException.badRequest("NO_EMAIL", "Wala pang email sa account na ito.");
        }
        if (learner.isEmailVerified()) {
            throw ApiException.badRequest("ALREADY_VERIFIED", "Beripikado na ang email.");
        }
        sendVerification(learner);
    }

    @Transactional
    public void removeEmail(UUID learnerId) {
        Learner learner = load(learnerId);
        emailTokenService.invalidateAll(learner, TokenType.VERIFY);
        emailTokenService.invalidateAll(learner, TokenType.RESET);
        learner.setParentEmail(null);
        learner.setEmailVerified(false);
        learnerRepository.save(learner);
    }

    @Transactional
    public void verifyEmail(String rawToken) {
        Learner learner = emailTokenService.consume(rawToken, TokenType.VERIFY);
        learner.setEmailVerified(true);
        learnerRepository.save(learner);
    }

    @Transactional
    public void changePassword(UUID learnerId, ChangePasswordRequest req) {
        Learner learner = load(learnerId);
        if (!passwordEncoder.matches(req.currentPassword(), learner.getPasswordHash())) {
            throw ApiException.badRequest("WRONG_PASSWORD", "Mali ang kasalukuyang password.");
        }
        if (!req.newPassword().equals(req.confirmPassword())) {
            throw ApiException.badRequest("PASSWORD_MISMATCH", "Hindi magkapareho ang password. Subukan ulit.");
        }
        learner.setPasswordHash(passwordEncoder.encode(req.newPassword()));
        learnerRepository.save(learner);
    }

    @Transactional
    public AccountResponse changeAvatar(UUID learnerId, String avatarCode) {
        if (!AvatarCatalog.isValid(avatarCode)) {
            throw ApiException.badRequest("INVALID_AVATAR", "Pumili ng avatar.");
        }
        Learner learner = load(learnerId);
        learner.setAvatarCode(avatarCode); // equipped avatar items stay on the new animal
        learnerRepository.save(learner);
        return getAccount(learnerId);
    }

    private void sendVerification(Learner learner) {
        emailTokenService.invalidateAll(learner, TokenType.VERIFY);
        String token = emailTokenService.create(learner, TokenType.VERIFY,
                LocalDateTime.now().plusHours(settings.getInt(SettingsService.VERIFY_VALID_HOURS)));
        String link = frontendUrl + "/verify-email?token=" + URLEncoder.encode(token, StandardCharsets.UTF_8);
        emailService.sendVerification(learner.getParentEmail(), learner.getNickname(), link);
    }

    private Learner load(UUID learnerId) {
        return learnerRepository.findById(learnerId).orElseThrow(() -> ApiException.notFound("Learner"));
    }
}

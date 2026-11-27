package com.larogramatika.account;

import com.larogramatika.account.AccountDtos.AccountResponse;
import com.larogramatika.common.ApiException;
import com.larogramatika.domain.Learner;
import com.larogramatika.domain.TokenType;
import com.larogramatika.repository.LearnerRepository;
import com.larogramatika.settings.SettingsService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.UUID;

/** Account settings (MVP): optional parent email, verified by a link valid for 24 hours. */
@Service
public class AccountService {

    private final LearnerRepository learnerRepository;
    private final EmailTokenService emailTokenService;
    private final EmailService emailService;
    private final SettingsService settings;
    private final String frontendUrl;

    public AccountService(LearnerRepository learnerRepository,
                          EmailTokenService emailTokenService, EmailService emailService,
                          SettingsService settings, @Value("${app.frontend-url}") String frontendUrl) {
        this.learnerRepository = learnerRepository;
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
    public void verifyEmail(String rawToken) {
        Learner learner = emailTokenService.consume(rawToken, TokenType.VERIFY);
        learner.setEmailVerified(true);
        learnerRepository.save(learner);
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

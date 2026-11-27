package com.larogramatika.account;

import com.larogramatika.common.ApiException;
import com.larogramatika.domain.EmailToken;
import com.larogramatika.domain.Learner;
import com.larogramatika.domain.TokenType;
import com.larogramatika.repository.EmailTokenRepository;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;

/** Creates random single-use tokens and stores only their SHA-256 hash (NFR-S9). */
@Service
public class EmailTokenService {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final EmailTokenRepository repository;

    public EmailTokenService(EmailTokenRepository repository) {
        this.repository = repository;
    }

    /** Returns the raw token to put in the email link. */
    public String create(Learner learner, TokenType type, LocalDateTime expiresAt) {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        String raw = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        EmailToken token = new EmailToken();
        token.setLearner(learner);
        token.setType(type);
        token.setTokenHash(hash(raw));
        token.setExpiresAt(expiresAt);
        repository.save(token);
        return raw;
    }

    /** Validates and marks the token as used. Returns the learner it belongs to. */
    public Learner consume(String raw, TokenType type) {
        EmailToken token = repository.findByTokenHash(hash(raw))
                .filter(t -> t.getType() == type)
                .orElseThrow(() -> ApiException.badRequest("INVALID_LINK", "Hindi gumagana ang link. Humingi ng bago."));
        if (token.getUsedAt() != null || token.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw ApiException.badRequest("LINK_EXPIRED", "Nag-expire na ang link. Humingi ng bago.");
        }
        token.setUsedAt(LocalDateTime.now());
        repository.save(token);
        return token.getLearner();
    }

    public void invalidateAll(Learner learner, TokenType type) {
        repository.invalidateAll(learner.getId(), type, LocalDateTime.now());
    }

    static String hash(String raw) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(raw.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}

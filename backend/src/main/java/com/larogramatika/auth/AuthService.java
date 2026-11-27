package com.larogramatika.auth;

import com.larogramatika.auth.AuthDtos.AuthResponse;
import com.larogramatika.auth.AuthDtos.LoginRequest;
import com.larogramatika.auth.AuthDtos.RegisterRequest;
import com.larogramatika.common.ApiException;
import com.larogramatika.domain.Learner;
import com.larogramatika.repository.LearnerRepository;
import com.larogramatika.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;

/** Account creation (SRS 1.1) and sign-in (SRS 1.2). */
@Service
public class AuthService {

    private final LearnerRepository learnerRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final LoginAttemptService loginAttemptService;

    public AuthService(LearnerRepository learnerRepository, PasswordEncoder passwordEncoder,
                       JwtService jwtService, LoginAttemptService loginAttemptService) {
        this.learnerRepository = learnerRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.loginAttemptService = loginAttemptService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        if (!req.password().equals(req.confirmPassword())) {
            throw ApiException.badRequest("PASSWORD_MISMATCH", "Hindi magkapareho ang password. Subukan ulit.");
        }
        if (!AvatarCatalog.isValid(req.avatarCode())) {
            throw ApiException.badRequest("INVALID_AVATAR", "Pumili ng avatar.");
        }
        // Checked again here in case two learners chose the same nickname at the same time.
        if (learnerRepository.existsByNicknameIgnoreCase(req.nickname())) {
            throw ApiException.conflict("NICKNAME_TAKEN", "May gumagamit na nito.");
        }
        Learner learner = new Learner();
        learner.setNickname(req.nickname());
        learner.setPasswordHash(passwordEncoder.encode(req.password()));
        learner.setAvatarCode(req.avatarCode());
        learner.setLastActiveAt(LocalDateTime.now());
        learnerRepository.save(learner);
        return new AuthResponse(jwtService.generateToken(learner.getId()), learner.getNickname(), learner.getAvatarCode());
    }

    @Transactional(noRollbackFor = ApiException.class)
    public AuthResponse login(LoginRequest req) {
        ApiException wrong = new ApiException(HttpStatus.UNAUTHORIZED, "BAD_CREDENTIALS", "Mali ang nickname o password.");
        Learner learner = learnerRepository.findByNicknameIgnoreCase(req.nickname().trim()).orElseThrow(() -> wrong);
        if (loginAttemptService.isLocked(learner)) {
            throw new ApiException(HttpStatus.LOCKED, "ACCOUNT_LOCKED", "Maghintay ng 5 minuto bago subukan ulit.",
                    Map.of("minutesLeft", loginAttemptService.minutesLeft(learner)));
        }
        if (!passwordEncoder.matches(req.password(), learner.getPasswordHash())) {
            loginAttemptService.recordFailure(learner);
            throw wrong;
        }
        loginAttemptService.recordSuccess(learner);
        return new AuthResponse(jwtService.generateToken(learner.getId()), learner.getNickname(), learner.getAvatarCode());
    }
}

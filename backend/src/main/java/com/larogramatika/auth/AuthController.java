package com.larogramatika.auth;

import com.larogramatika.auth.AuthDtos.AuthResponse;
import com.larogramatika.auth.AuthDtos.LoginRequest;
import com.larogramatika.auth.AuthDtos.NicknameAvailabilityResponse;
import com.larogramatika.auth.AuthDtos.RegisterRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final NicknameSuggestionService suggestionService;

    public AuthController(AuthService authService, NicknameSuggestionService suggestionService) {
        this.authService = authService;
        this.suggestionService = suggestionService;
    }

    @GetMapping("/nicknames/{nickname}/availability")
    public NicknameAvailabilityResponse checkNickname(@PathVariable String nickname) {
        boolean available = suggestionService.isAvailable(nickname);
        return new NicknameAvailabilityResponse(available, available ? List.of() : suggestionService.suggest(nickname));
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse register(@Valid @RequestBody RegisterRequest req) {
        return authService.register(req);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest req) {
        return authService.login(req);
    }

    /** JWTs are stateless; the front end discards the token. Kept for a clear API. */
    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout() {
    }
}

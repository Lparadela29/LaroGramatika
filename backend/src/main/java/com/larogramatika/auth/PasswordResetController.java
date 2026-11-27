package com.larogramatika.auth;

import com.larogramatika.auth.AuthDtos.ResetConfirmRequest;
import com.larogramatika.auth.AuthDtos.ResetRequest;
import com.larogramatika.auth.AuthDtos.ResetRequestResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth/password-reset")
public class PasswordResetController {

    private final PasswordResetService passwordResetService;

    public PasswordResetController(PasswordResetService passwordResetService) {
        this.passwordResetService = passwordResetService;
    }

    @PostMapping("/request")
    public ResetRequestResponse requestReset(@Valid @RequestBody ResetRequest req) {
        return passwordResetService.requestReset(req.nickname());
    }

    @PostMapping("/confirm")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void confirmReset(@Valid @RequestBody ResetConfirmRequest req) {
        passwordResetService.confirmReset(req);
    }
}

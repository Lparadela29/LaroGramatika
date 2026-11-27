package com.larogramatika.account;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public final class AccountDtos {

    private AccountDtos() {
    }

    public record AccountResponse(String nickname, String avatarCode, String parentEmail, boolean emailVerified) {
    }

    public record EmailRequest(@NotBlank @Email(message = "Hindi tama ang email.") String email) {
    }

    public record TokenRequest(@NotBlank String token) {
    }
}

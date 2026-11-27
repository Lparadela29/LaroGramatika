package com.larogramatika.account;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class AccountDtos {

    private AccountDtos() {
    }

    public record AccountResponse(String nickname, String avatarCode, String parentEmail, boolean emailVerified) {
    }

    public record EmailRequest(@NotBlank @Email(message = "Hindi tama ang email.") String email) {
    }

    public record TokenRequest(@NotBlank String token) {
    }

    public record ChangePasswordRequest(
            @NotBlank String currentPassword,
            @NotBlank @Size(min = 6, max = 72, message = "Ang password ay hindi bababa sa 6 na titik.") String newPassword,
            @NotBlank String confirmPassword) {
    }

    public record AvatarRequest(@NotBlank String avatarCode) {
    }
}

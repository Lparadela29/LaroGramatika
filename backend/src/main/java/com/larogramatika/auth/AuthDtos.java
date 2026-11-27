package com.larogramatika.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

/** Request and response DTOs for Module 1 (accounts). */
public final class AuthDtos {

    private AuthDtos() {
    }

    public record RegisterRequest(
            @NotBlank(message = "Maglagay ng nickname.")
            @Pattern(regexp = "^[A-Za-z0-9]{3,15}$", message = "Ang nickname ay 3 hanggang 15 na letra o numero.")
            String nickname,
            @NotBlank @Size(min = 6, max = 72, message = "Ang password ay hindi bababa sa 6 na titik.")
            String password,
            @NotBlank String confirmPassword,
            @NotBlank(message = "Pumili ng avatar.") String avatarCode) {
    }

    public record LoginRequest(@NotBlank String nickname, @NotBlank String password) {
    }

    public record AuthResponse(String token, String nickname, String avatarCode) {
    }

    public record NicknameAvailabilityResponse(boolean available, List<String> suggestions) {
    }

    public record ResetRequest(@NotBlank String nickname) {
    }

    public record ResetRequestResponse(boolean emailSent) {
    }

    public record ResetConfirmRequest(
            @NotBlank String token,
            @NotBlank @Size(min = 6, max = 72, message = "Ang password ay hindi bababa sa 6 na titik.") String newPassword,
            @NotBlank String confirmPassword) {
    }
}

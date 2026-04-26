package com.huynhne.department.backend.dto.auth;

import java.time.Instant;
import java.util.UUID;

import com.huynhne.department.backend.domain.RoleType;
import com.huynhne.department.backend.domain.UserStatus;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public final class AuthDtos {

    private AuthDtos() {
    }

    public record RegisterRequest(
        @NotBlank @Size(max = 120) String fullName,
        @NotBlank @Email @Size(max = 120) String email,
        @NotBlank @Size(min = 8, max = 64) String password,
        @Pattern(regexp = "^[0-9+\\-\\s]{8,20}$", message = "Phone must be 8-20 characters") String phone
    ) {
    }

    public record LoginRequest(
        @NotBlank @Email String email,
        @NotBlank String password
    ) {
    }

    public record UserSessionResponse(
        UUID id,
        String fullName,
        String email,
        String phone,
        String avatarUrl,
        RoleType role,
        UserStatus status,
        Instant lastLoginAt
    ) {
    }

    public record AuthResponse(
        String message,
        UserSessionResponse user
    ) {
    }
}

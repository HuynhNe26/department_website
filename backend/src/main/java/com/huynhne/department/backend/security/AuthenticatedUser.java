package com.huynhne.department.backend.security;

import java.util.UUID;

import com.huynhne.department.backend.domain.RoleType;

public record AuthenticatedUser(
    UUID id,
    String email,
    RoleType role
) {
}

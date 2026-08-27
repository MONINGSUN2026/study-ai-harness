package com.testboard.backend.auth.dto;

import com.testboard.backend.entity.User;

/**
 * API-6, API-7 응답 DTO.
 *
 * <p>passwordHash, createdAt, updatedAt 등 내부 정보는 응답에서 제외한다 (DEV-SPEC-001 §4).
 */
public record AuthUserResponse(
    Long userKey,
    String username,
    String displayName,
    String role
) {
    public static AuthUserResponse from(User user) {
        return new AuthUserResponse(
            user.getUserKey(),
            user.getUsername(),
            user.getDisplayName(),
            user.getRole()
        );
    }
}

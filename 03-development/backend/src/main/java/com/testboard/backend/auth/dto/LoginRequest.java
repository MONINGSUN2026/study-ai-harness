package com.testboard.backend.auth.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * API-7 로그인 요청 DTO.
 *
 * <p>Bean Validation으로 입력값 누락만 검증한다. 실제 인증(아이디/비밀번호 매칭)은
 * {@code AuthenticationManager}가 수행한다.
 */
public record LoginRequest(
    @NotBlank String username,
    @NotBlank String password
) {
}

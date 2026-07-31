package com.testboard.backend.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * API-6 회원가입 요청 DTO.
 *
 * <p>Bean Validation으로 형식 검증을 수행하고, 도메인 규칙(username 중복, password 강도 등)은
 * service 레이어에서 별도로 검증한다.
 *
 * <p>username 정규식은 영문/숫자/언더스코어만 허용하며, 로그인 id로 안전하게 다룰 수 있는
 * 최소 문자 집합으로 제한한다.
 */
public record SignupRequest(
    @NotBlank
    @Size(min = 4, max = 100)
    @Pattern(regexp = "^[A-Za-z0-9_]+$", message = "username은 영문, 숫자, 언더스코어만 허용합니다")
    String username,

    @NotBlank
    @Size(min = 8, max = 100)
    String password,

    @NotBlank
    @Size(max = 100)
    String displayName
) {
}

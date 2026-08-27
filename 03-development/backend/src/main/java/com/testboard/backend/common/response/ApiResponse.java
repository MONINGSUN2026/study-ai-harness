package com.testboard.backend.common.response;

import java.time.LocalDateTime;

/**
 * 표준 응답 래퍼 (DEV-SPEC-001 §4).
 *
 * 성공 응답의 공통 구조: code, message, data, timestamp.
 * 에러 응답은 별도의 ErrorResponse record를 사용한다.
 *
 * @param <T> 응답 본문 타입
 */
public record ApiResponse<T>(
    String code,
    String message,
    T data,
    LocalDateTime timestamp
) {
    private static final String OK_CODE = "OK";
    private static final String OK_MESSAGE = "success";

    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(OK_CODE, OK_MESSAGE, data, LocalDateTime.now());
    }

    public static <T> ApiResponse<T> ok() {
        return ok(null);
    }
}
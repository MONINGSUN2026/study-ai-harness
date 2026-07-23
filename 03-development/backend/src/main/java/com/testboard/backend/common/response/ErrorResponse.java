package com.testboard.backend.common.response;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 표준 에러 응답 (DEV-SPEC-001 §4 엄격 준수).
 *
 * 필드: code, message, details, timestamp.
 * - details는 검증 오류처럼 필요한 경우에만 사용한다.
 * - stack trace, SQL, token, session id, 내부 경로, 민감 정보는 포함하지 않는다.
 */
public record ErrorResponse(
    String code,
    String message,
    Map<String, String> details,
    LocalDateTime timestamp
) {
    public static ErrorResponse of(String code, String message) {
        return new ErrorResponse(code, message, null, LocalDateTime.now());
    }

    public static ErrorResponse of(String code, String message, Map<String, String> details) {
        return new ErrorResponse(code, message, details, LocalDateTime.now());
    }
}
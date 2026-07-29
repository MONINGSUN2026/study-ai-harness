package com.testboard.backend.common.exception;

import org.springframework.http.HttpStatus;

/**
 * 비즈니스/시스템 오류 코드 enum.
 *
 * 각 상수는 (machine-readable code, HTTP status, 기본 메시지)의 묶음이다.
 * 응답에 노출되는 code는 client가 기계적으로 분류할 수 있도록 설계한다.
 *
 * <p>성공 응답(2xx)은 본 enum에 포함하지 않는다.
 * 성공 응답 형식이 필요한 경우 {@code ApiResponse}의 자체 상수 또는
 * 각 도메인의 응답 DTO에 정의한다.
 */
public enum ErrorCode {
    BAD_REQUEST("REQ-4000", HttpStatus.BAD_REQUEST, "잘못된 요청입니다"),
    UNAUTHORIZED("AUTH-4010", HttpStatus.UNAUTHORIZED, "인증이 필요합니다"),
    FORBIDDEN("AUTH-4030", HttpStatus.FORBIDDEN, "권한이 없습니다"),
    NOT_FOUND("REQ-4040", HttpStatus.NOT_FOUND, "리소스를 찾을 수 없습니다"),
    METHOD_NOT_ALLOWED("REQ-4050", HttpStatus.METHOD_NOT_ALLOWED, "허용되지 않는 HTTP 메서드입니다"),
    NOT_ACCEPTABLE("REQ-4060", HttpStatus.NOT_ACCEPTABLE, "요청한 Accept 헤더를 만족할 수 없습니다"),
    CONFLICT("REQ-4090", HttpStatus.CONFLICT, "요청이 현재 리소스 상태와 충돌합니다"),
    PAYLOAD_TOO_LARGE("REQ-4130", HttpStatus.PAYLOAD_TOO_LARGE, "요청 크기가 제한을 초과했습니다"),
    UNSUPPORTED_MEDIA_TYPE("REQ-4150", HttpStatus.UNSUPPORTED_MEDIA_TYPE, "지원하지 않는 Content-Type입니다"),
    VALIDATION_FAILED("REQ-4220", HttpStatus.UNPROCESSABLE_ENTITY, "입력값 검증에 실패했습니다"),
    INTERNAL_ERROR("SYS-5000", HttpStatus.INTERNAL_SERVER_ERROR, "서버 오류가 발생했습니다");

    private final String code;
    private final HttpStatus status;
    private final String defaultMessage;

    ErrorCode(String code, HttpStatus status, String defaultMessage) {
        this.code = code;
        this.status = status;
        this.defaultMessage = defaultMessage;
    }

    public String getCode() {
        return code;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getDefaultMessage() {
        return defaultMessage;
    }
}
package com.testboard.backend.common.exception;

/**
 * 도메인 레벨 비즈니스 예외.
 *
 * service/controller에서 의도적으로 발생시키며,
 * GlobalExceptionHandler가 ErrorCode를 기반으로 응답을 매핑한다.
 */
public class BusinessException extends RuntimeException {

    private final ErrorCode errorCode;

    public BusinessException(ErrorCode errorCode) {
        super(errorCode.getDefaultMessage());
        this.errorCode = errorCode;
    }

    public BusinessException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }
}
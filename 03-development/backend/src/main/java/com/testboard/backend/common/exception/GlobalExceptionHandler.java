package com.testboard.backend.common.exception;

import com.testboard.backend.common.response.ErrorResponse;

import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.BindException;
import org.springframework.web.HttpMediaTypeNotAcceptableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.NoHandlerFoundException;

import java.util.HashMap;
import java.util.Map;

/**
 * 전역 예외 처리 (DEV-SPEC-001 §4).
 *
 * <p>응답에는 stack trace, SQL, token, session id, 내부 경로, 민감 정보를 절대 포함하지 않는다.
 * 상세 정보는 서버 로그에만 남긴다.
 *
 * <p>Spring Security 필터 체인에서 발생하는 인증/인가 실패는
 * {@code SecurityConfig.authenticationEntryPoint} /
 * {@code SecurityConfig.accessDeniedHandler} 가 직접 처리하므로,
 * 본 핸들러는 controller 레이어의 {@code @PreAuthorize} 등으로 도메인 내부에서
 * 던져진 {@link AuthenticationException} / {@link AccessDeniedException} 만 처리한다.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * 도메인 비즈니스 예외: ErrorCode에 정의된 status/code로 응답한다.
     */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> handleBusiness(BusinessException ex) {
        ErrorCode code = ex.getErrorCode();
        return ResponseEntity.status(code.getStatus())
            .body(ErrorResponse.of(code.getCode(), ex.getMessage()));
    }

    /**
     * Bean Validation 실패: 필드별 메시지를 details에 담아 반환한다.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, Object> details = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error ->
            details.put(error.getField(), error.getDefaultMessage()));
        ErrorCode code = ErrorCode.VALIDATION_FAILED;
        return ResponseEntity.status(code.getStatus())
            .body(ErrorResponse.of(code.getCode(), code.getDefaultMessage(), details));
    }

    /**
     * Malformed JSON 등 request body 파싱 실패: BAD_REQUEST로 매핑한다.
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleMessageNotReadable(HttpMessageNotReadableException ex) {
        log.debug("Malformed request body: {}", ex.getMessage());
        ErrorCode code = ErrorCode.BAD_REQUEST;
        return ResponseEntity.status(code.getStatus())
            .body(ErrorResponse.of(code.getCode(), code.getDefaultMessage()));
    }

    /**
     * path variable / request parameter 타입 변환 실패: BAD_REQUEST로 매핑한다.
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        log.debug("Type mismatch: {}", ex.getMessage());
        ErrorCode code = ErrorCode.BAD_REQUEST;
        return ResponseEntity.status(code.getStatus())
            .body(ErrorResponse.of(code.getCode(), code.getDefaultMessage()));
    }

    /**
     * 필수 request parameter 누락: BAD_REQUEST로 매핑한다.
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorResponse> handleMissingParameter(MissingServletRequestParameterException ex) {
        log.debug("Missing parameter: {}", ex.getMessage());
        ErrorCode code = ErrorCode.BAD_REQUEST;
        return ResponseEntity.status(code.getStatus())
            .body(ErrorResponse.of(code.getCode(), code.getDefaultMessage()));
    }

    /**
     * 매핑되지 않는 URL: NOT_FOUND로 매핑한다.
     * application.yml에 spring.web.resources.add-mappings=false 및
     * throw-exception-if-no-handler-found=true 가 설정되어야 동작한다.
     */
    @ExceptionHandler(NoHandlerFoundException.class)
    public ResponseEntity<ErrorResponse> handleNoHandler(NoHandlerFoundException ex) {
        ErrorCode code = ErrorCode.NOT_FOUND;
        return ResponseEntity.status(code.getStatus())
            .body(ErrorResponse.of(code.getCode(), code.getDefaultMessage()));
    }

    /**
     * Spring Security 인가 실패 (controller 레이어): 일반화된 메시지만 반환하고 상세는 debug 로그에 남긴다.
     * 필터 체인 단계의 인가 실패는 SecurityConfig.accessDeniedHandler가 처리한다.
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDenied(AccessDeniedException ex) {
        log.debug("Access denied: {}", ex.getMessage());
        ErrorCode code = ErrorCode.FORBIDDEN;
        return ResponseEntity.status(code.getStatus())
            .body(ErrorResponse.of(code.getCode(), code.getDefaultMessage()));
    }

    /**
     * Spring Security 인증 실패 (controller 레이어): 일반화된 메시지만 반환하고 상세는 debug 로그에 남긴다.
     * 필터 체인 단계의 인증 실패는 SecurityConfig.authenticationEntryPoint가 처리한다.
     */
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponse> handleAuth(AuthenticationException ex) {
        log.debug("Authentication failed: {}", ex.getMessage());
        ErrorCode code = ErrorCode.UNAUTHORIZED;
        return ResponseEntity.status(code.getStatus())
            .body(ErrorResponse.of(code.getCode(), code.getDefaultMessage()));
    }

    /**
     * 지원하지 않는 HTTP method 호출: 405 METHOD_NOT_ALLOWED로 매핑하고,
     * RFC 7231 §6.5.5에 따라 응답 헤더에 {@code Allow} 를 함께 전달한다.
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMethodNotSupported(HttpRequestMethodNotSupportedException ex) {
        HttpHeaders headers = new HttpHeaders();
        if (ex.getSupportedHttpMethods() != null) {
            headers.setAllow(ex.getSupportedHttpMethods());
        }
        ErrorCode code = ErrorCode.METHOD_NOT_ALLOWED;
        return ResponseEntity.status(code.getStatus())
            .headers(headers)
            .body(ErrorResponse.of(code.getCode(), code.getDefaultMessage()));
    }

    /**
     * DB 제약 조건 위반(중복 ID, FK 위반 등): CONFLICT로 매핑한다.
     * 도메인 진입 후 회원가입 중복 username 등에서 가장 흔히 발화한다.
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrity(DataIntegrityViolationException ex) {
        log.debug("Data integrity violation: {}",
            ex.getMostSpecificCause() != null ? ex.getMostSpecificCause().getMessage() : ex.getMessage());
        ErrorCode code = ErrorCode.CONFLICT;
        return ResponseEntity.status(code.getStatus())
            .body(ErrorResponse.of(code.getCode(), code.getDefaultMessage()));
    }

    /**
     * 지원하지 않는 Content-Type: 415로 매핑한다.
     */
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMediaTypeNotSupported(HttpMediaTypeNotSupportedException ex) {
        HttpHeaders headers = new HttpHeaders();
        if (ex.getSupportedMediaTypes() != null) {
            headers.setAccept(ex.getSupportedMediaTypes());
        }
        ErrorCode code = ErrorCode.UNSUPPORTED_MEDIA_TYPE;
        return ResponseEntity.status(code.getStatus())
            .headers(headers)
            .body(ErrorResponse.of(code.getCode(), code.getDefaultMessage()));
    }

    /**
     * 응답 가능한 Content-Type이 없음: 406로 매핑한다.
     */
    @ExceptionHandler(HttpMediaTypeNotAcceptableException.class)
    public ResponseEntity<ErrorResponse> handleMediaTypeNotAcceptable(HttpMediaTypeNotAcceptableException ex) {
        ErrorCode code = ErrorCode.NOT_ACCEPTABLE;
        return ResponseEntity.status(code.getStatus())
            .body(ErrorResponse.of(code.getCode(), code.getDefaultMessage()));
    }

    /**
     * form-binding 검증 실패(@ModelAttribute @Valid 등): VALIDATION_FAILED로 매핑한다.
     */
    @ExceptionHandler(BindException.class)
    public ResponseEntity<ErrorResponse> handleBindException(BindException ex) {
        Map<String, Object> details = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error ->
            details.put(error.getField(), error.getDefaultMessage()));
        ErrorCode code = ErrorCode.VALIDATION_FAILED;
        return ResponseEntity.status(code.getStatus())
            .body(ErrorResponse.of(code.getCode(), code.getDefaultMessage(), details));
    }

    /**
     * Bean Validation 실패(@RequestParam @Valid 등): 필드별 메시지를 details에 담아 반환한다.
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraintViolation(ConstraintViolationException ex) {
        Map<String, Object> details = new HashMap<>();
        ex.getConstraintViolations().forEach(v ->
            details.put(v.getPropertyPath().toString(), v.getMessage()));
        ErrorCode code = ErrorCode.VALIDATION_FAILED;
        return ResponseEntity.status(code.getStatus())
            .body(ErrorResponse.of(code.getCode(), code.getDefaultMessage(), details));
    }

    /**
     * 필수 request header 누락: BAD_REQUEST로 매핑한다.
     */
    @ExceptionHandler(MissingRequestHeaderException.class)
    public ResponseEntity<ErrorResponse> handleMissingHeader(MissingRequestHeaderException ex) {
        log.debug("Missing required header: {}", ex.getHeaderName());
        ErrorCode code = ErrorCode.BAD_REQUEST;
        return ResponseEntity.status(code.getStatus())
            .body(ErrorResponse.of(code.getCode(), code.getDefaultMessage()));
    }

    /**
     * 업로드 크기 초과: PAYLOAD_TOO_LARGE로 매핑한다.
     */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ErrorResponse> handleMaxUploadSize(MaxUploadSizeExceededException ex) {
        log.debug("Upload size exceeded: {}", ex.getMessage());
        ErrorCode code = ErrorCode.PAYLOAD_TOO_LARGE;
        return ResponseEntity.status(code.getStatus())
            .body(ErrorResponse.of(code.getCode(), code.getDefaultMessage()));
    }

    /**
     * 그 외 모든 예외: 응답은 일반화된 INTERNAL_ERROR만 노출하고, stack trace는 서버 로그에 남긴다.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnknown(Exception ex) {
        log.error("Unhandled exception", ex);
        ErrorCode code = ErrorCode.INTERNAL_ERROR;
        return ResponseEntity.status(code.getStatus())
            .body(ErrorResponse.of(code.getCode(), code.getDefaultMessage()));
    }
}
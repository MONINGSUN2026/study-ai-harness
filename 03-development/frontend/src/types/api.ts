/**
 * 백엔드 공통 응답 래퍼 (DEV-SPEC-001 §4).
 *
 * 성공 응답 형태: { code: "OK", message: "success", data: T, timestamp }
 */
export interface ApiResponse<T> {
    code: string;
    message: string;
    data: T;
    timestamp: string;
}

/**
 * 백엔드 공통 에러 응답 (DEV-SPEC-001 §4).
 *
 * 형태: { code, message, details, timestamp }
 * details는 검증 오류처럼 필요한 경우에만 채워지며 null일 수 있다.
 */
export interface ErrorResponse {
    code: string;
    message: string;
    details: unknown;
    timestamp: string;
}

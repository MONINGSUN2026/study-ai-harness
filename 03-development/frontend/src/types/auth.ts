/**
 * 인증 사용자 응답 DTO (API-6, API-7, API-8, API-9).
 * passwordHash 등 내부 정보는 제외한다.
 */
export interface AuthUserResponse {
    userKey: number;
    username: string;
    displayName: string;
    role: string;
}

/** 회원가입 요청 DTO (API-6). */
export interface SignupRequest {
    username: string;
    password: string;
    displayName: string;
}

/** 로그인 요청 DTO (API-7). */
export interface LoginRequest {
    username: string;
    password: string;
}

/**
 * 프로필 수정 요청 DTO (API-10).
 * 각 필드는 선택적으로 수정 가능하며 최소 한 필드는 필요하다.
 */
export interface ProfileUpdateRequest {
    displayName?: string;
    newPassword?: string;
}

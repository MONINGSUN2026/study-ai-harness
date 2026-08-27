/**
 * 폼 입력값 검증 규칙과 상수.
 * 백엔드 validation 과 일치하도록 최소/최대 길이와 패턴을 정의한다.
 */

export const USERNAME_MIN = 4;
export const USERNAME_MAX = 100;
export const PASSWORD_MIN = 8;
export const PASSWORD_MAX = 100;
export const DISPLAY_NAME_MIN = 1;
export const DISPLAY_NAME_MAX = 100;
export const TITLE_MIN = 1;
export const TITLE_MAX = 200;

const USERNAME_PATTERN = /^[A-Za-z0-9_]+$/;

/**
 * 아이디(username) 검증.
 * 4~100자, 영문/숫자/언더스코어만 허용한다.
 */
export function validateUsername(value: string): string | null {
    if (value.length < USERNAME_MIN || value.length > USERNAME_MAX) {
        return `아이디는 ${USERNAME_MIN}~${USERNAME_MAX}자여야 합니다.`;
    }
    if (!USERNAME_PATTERN.test(value)) {
        return "아이디는 영문, 숫자, 언더스코어(_)만 사용할 수 있습니다.";
    }
    return null;
}

/**
 * 비밀번호 검증.
 * 8~100자여야 한다.
 */
export function validatePassword(value: string): string | null {
    if (value.length < PASSWORD_MIN || value.length > PASSWORD_MAX) {
        return `비밀번호는 ${PASSWORD_MIN}~${PASSWORD_MAX}자여야 합니다.`;
    }
    return null;
}

/**
 * 표시 이름(displayName) 검증.
 * 1~100자여야 한다.
 */
export function validateDisplayName(value: string): string | null {
    if (value.length < DISPLAY_NAME_MIN || value.length > DISPLAY_NAME_MAX) {
        return `표시 이름은 ${DISPLAY_NAME_MIN}~${DISPLAY_NAME_MAX}자여야 합니다.`;
    }
    return null;
}

/**
 * 게시글 제목 검증.
 * 1~200자여야 한다.
 */
export function validateTitle(value: string): string | null {
    if (value.length < TITLE_MIN || value.length > TITLE_MAX) {
        return `제목은 ${TITLE_MIN}~${TITLE_MAX}자여야 합니다.`;
    }
    return null;
}

/**
 * 게시글 본문 검증.
 * 1자 이상이어야 한다.
 */
export function validateContent(value: string): string | null {
    if (value.length === 0) {
        return "본문을 입력해주세요.";
    }
    return null;
}

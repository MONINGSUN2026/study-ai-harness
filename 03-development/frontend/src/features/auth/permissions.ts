import type { AuthUserResponse, PostListResponse } from "@/types";

/**
 * 백엔드 TB_USER.ROLE 컬럼에 저장되는 관리자 role 값.
 * AuthUserResponse.role 은 DB 의 원시 값("USER" 또는 "ADMIN")을 그대로 반환한다.
 * Spring Security 의 "ROLE_" prefix 는 백엔드 권한 부여 시에만 사용된다.
 */
const ADMIN_ROLE = "ADMIN";

/**
 * 사용자가 인증되었는지(로그인 상태인지) 판단한다.
 */
export function isAuthenticated(user: AuthUserResponse | null): user is AuthUserResponse {
    return user !== null;
}

/**
 * 사용자가 관리자 권한인지 판단한다.
 * 백엔드 AuthUserResponse.role 은 "ADMIN" 또는 "USER" 값을 가진다.
 */
export function isAdmin(user: AuthUserResponse | null): boolean {
    if (!user) {
        return false;
    }
    return user.role === ADMIN_ROLE;
}

/**
 * 사용자가 해당 게시글의 작성자인지 판단한다.
 * post.authorUserKey 와 user.userKey 가 일치하면 작성자다.
 */
export function isAuthor(post: PostListResponse, user: AuthUserResponse | null): boolean {
    if (!user) {
        return false;
    }
    return post.authorUserKey === user.userKey;
}

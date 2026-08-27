import type {
    ApiResponse,
    AuthUserResponse,
    ErrorResponse,
    LoginRequest,
    PostCreateRequest,
    PostDetailResponse,
    PostListPage,
    PostSearchRequest,
    PostUpdateRequest,
    ProfileUpdateRequest,
    SignupRequest,
} from "@/types";

/**
 * API 베이스 URL.
 * 기본값을 빈 문자열로 두어 same-origin 상대경로(/api/...)를 사용한다.
 * next.config rewrites가 /api/* 를 백엔드(localhost:8011)로 프록시한다.
 * 서버 컴포넌트 등 별도 베이스가 필요하면 NEXT_PUBLIC_API_BASE_URL로 오버라이드한다.
 */
const API_BASE_URL = process.env.NEXT_PUBLIC_API_BASE_URL ?? "";

/**
 * API 호출 실패 시 throw 되는 에러.
 * 백엔드 ErrorResponse(code, message, details, timestamp)를 그대로 담는다.
 * 본문이 JSON이 아닌 경우(예: Spring Security 기본 에러)에는 status로 폴백한다.
 */
export class ApiError extends Error {
    readonly status: number;
    readonly code: string;
    readonly details: unknown;
    readonly timestamp: string;

    constructor(status: number, response: ErrorResponse) {
        super(response.message);
        this.name = "ApiError";
        this.status = status;
        this.code = response.code;
        this.details = response.details;
        this.timestamp = response.timestamp;
    }
}

export function isApiError(error: unknown): error is ApiError {
    return error instanceof ApiError;
}

/**
 * ErrorResponse 형태인지 좁히는 type guard.
 * details는 unknown 그대로 둔다.
 */
function isErrorResponse(value: unknown): value is ErrorResponse {
    if (typeof value !== "object" || value === null) {
        return false;
    }
    const obj = value as Record<string, unknown>;
    return (
        typeof obj.code === "string" &&
        typeof obj.message === "string" &&
        typeof obj.timestamp === "string"
    );
}

/**
 * 실패 응답을 ApiError로 변환한다.
 * 본문이 ErrorResponse 형태가 아니면 status로 의미 있는 에러를 구성한다.
 */
async function buildApiError(res: Response): Promise<ApiError> {
    let body: unknown = null;
    try {
        body = await res.json();
    } catch {
        // 본문이 JSON이 아닌 경우.
        return new ApiError(res.status, {
            code: String(res.status),
            message: res.statusText || `요청 실패: ${res.status}`,
            details: null,
            timestamp: new Date().toISOString(),
        });
    }

    if (isErrorResponse(body)) {
        return new ApiError(res.status, body);
    }

    // ErrorResponse 형태가 아닌 JSON 본문(예: Spring 기본 에러) 폴백.
    const message =
        typeof body === "object" &&
        body !== null &&
        typeof (body as Record<string, unknown>).message === "string"
            ? ((body as Record<string, unknown>).message as string)
            : `요청 실패: ${res.status}`;
    return new ApiError(res.status, {
        code: String(res.status),
        message,
        details: body,
        timestamp: new Date().toISOString(),
    });
}

/**
 * 공통 fetch 래퍼.
 * - 모든 요청에 credentials: "include"를 적용하여 세션 쿠키(JSESSIONID) 전송.
 * - 공통 응답 래퍼(ApiResponse<T>)를 언랩하여 data만 반환.
 * - 실패 응답은 ErrorResponse를 파싱한 ApiError를 throw.
 *
 * @returns 성공 응답의 data 필드. 본문이 없는 응답(void)은 undefined.
 */
async function request<T>(
    method: string,
    path: string,
    body?: unknown,
): Promise<T> {
    const url = `${API_BASE_URL}${path}`;
    const headers: Record<string, string> = {};
    if (body !== undefined) {
        headers["Content-Type"] = "application/json";
    }

    const res = await fetch(url, {
        method,
        headers,
        credentials: "include",
        body: body === undefined ? undefined : JSON.stringify(body),
    });

    if (!res.ok) {
        throw await buildApiError(res);
    }

    // 본문이 없는 응답(void) 처리. DELETE, logout은 data: null 로 올 수 있다.
    const contentType = res.headers.get("content-type") ?? "";
    if (!contentType.includes("application/json")) {
        return undefined as T;
    }

    const payload = (await res.json()) as ApiResponse<T>;
    return payload.data;
}

/**
 * 백엔드 API 클라이언트.
 * 프론트엔드에서는 상대경로 /api/... 만 사용하며, rewrites 프록시로 백엔드로 전달된다.
 */
export const api = {
    // --- 게시글 ---
    /**
     * API-1 게시글 목록 조회 (검색 + 페이징).
     * q는 제목+본문 통합 검색, author는 작성자 username/displayName 검색.
     * page/size 생략 시 백엔드 기본값(1/10)이 적용된다.
     */
    listPosts: (params?: PostSearchRequest): Promise<PostListPage> => {
        const qs = new URLSearchParams();
        if (params?.q) qs.set("q", params.q);
        if (params?.author) qs.set("author", params.author);
        if (params?.page) qs.set("page", String(params.page));
        if (params?.size) qs.set("size", String(params.size));
        const query = qs.toString();
        return request<PostListPage>(
            "GET",
            `/api/posts${query ? `?${query}` : ""}`,
        );
    },

    /** API-2 게시글 상세 조회 */
    getPost: (postKey: number): Promise<PostDetailResponse> =>
        request<PostDetailResponse>("GET", `/api/posts/${postKey}`),

    /** API-3 게시글 작성. PostCreateRequest는 정확히 { title, content } 만 보낸다. */
    createPost: (body: PostCreateRequest): Promise<PostDetailResponse> =>
        request<PostDetailResponse>("POST", "/api/posts", body),

    /** API-4 게시글 수정. PostUpdateRequest는 정확히 { title, content } 만 보낸다. */
    updatePost: (
        postKey: number,
        body: PostUpdateRequest,
    ): Promise<PostDetailResponse> =>
        request<PostDetailResponse>("PUT", `/api/posts/${postKey}`, body),

    /** API-5 게시글 삭제 */
    deletePost: (postKey: number): Promise<void> =>
        request<void>("DELETE", `/api/posts/${postKey}`),

    // --- 인증 ---
    /** API-6 회원가입 (201) */
    signup: (body: SignupRequest): Promise<AuthUserResponse> =>
        request<AuthUserResponse>("POST", "/api/auth/signup", body),

    /** API-7 로그인 */
    login: (body: LoginRequest): Promise<AuthUserResponse> =>
        request<AuthUserResponse>("POST", "/api/auth/login", body),

    /** API-8 로그아웃 */
    logout: (): Promise<void> => request<void>("POST", "/api/auth/logout"),

    /** API-9 내 정보 조회 */
    me: (): Promise<AuthUserResponse> =>
        request<AuthUserResponse>("GET", "/api/auth/me"),

    /** API-10 프로필 수정 */
    updateProfile: (body: ProfileUpdateRequest): Promise<AuthUserResponse> =>
        request<AuthUserResponse>("PATCH", "/api/auth/me", body),
};

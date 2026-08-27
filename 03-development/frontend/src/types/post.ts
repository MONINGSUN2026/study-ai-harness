/**
 * 게시글 목록 항목 응답 DTO (API-1).
 * 목록 응답에는 본문이 포함되지 않는다.
 */
export interface PostListResponse {
    postKey: number;
    title: string;
    authorUserKey: number;
    authorUsername: string;
    authorDisplayName: string;
    createdAt: string;
    updatedAt: string;
}

/**
 * 게시글 목록 페이징 응답 (API-1).
 * 검색 조건(q, author)과 페이징(page, size) 결과를 items와 메타데이터로 담는다.
 */
export interface PostListPage {
    items: PostListResponse[];
    totalCount: number;
    page: number;
    size: number;
    totalPages: number;
}

/**
 * 게시글 목록 검색 요청 DTO (API-1).
 * 모든 필드는 optional이며 생략 시 백엔드 기본값이 적용된다.
 */
export interface PostSearchRequest {
    q?: string;
    author?: string;
    page?: number;
    size?: number;
}

/**
 * 게시글 상세 응답 DTO (API-2).
 * PostListResponse 필드에 본문(content)이 추가된다.
 */
export interface PostDetailResponse extends PostListResponse {
    content: string;
}

/**
 * 게시글 작성 요청 DTO (API-3).
 * 백엔드가 @JsonAnySetter로 알 수 없는 필드를 거부하므로 정확히 두 필드만 보낸다.
 */
export interface PostCreateRequest {
    title: string;
    content: string;
}

/**
 * 게시글 수정 요청 DTO (API-4).
 * 작성자 식별자와 권한은 요청에서 받지 않고 인증 principal로 결정한다.
 */
export interface PostUpdateRequest {
    title: string;
    content: string;
}

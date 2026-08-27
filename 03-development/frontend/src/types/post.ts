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

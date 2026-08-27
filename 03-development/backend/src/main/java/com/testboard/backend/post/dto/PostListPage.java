package com.testboard.backend.post.dto;

import java.util.List;

/**
 * API-1 게시글 목록 페이지 응답 DTO.
 *
 * <p>검색 조건에 매칭된 게시글 목록(items)과 페이지네이션 메타 정보를 함께 반환한다.
 */
public record PostListPage(
    List<PostListResponse> items,
    long totalCount,
    int page,
    int size,
    int totalPages
) {
}

package com.testboard.backend.post.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

/**
 * API-1 게시글 검색·페이징 요청 DTO.
 *
 * <p>q는 제목·본문 키워드, author는 작성자 username/displayName 키워드를 의미한다.
 * page/size는 null 허용이며 null인 경우 service에서 기본값으로 정규화한다.
 * null 값은 Jakarta Validation 제약을 통과하며, 값이 있는 경우에만 범위 검증이 적용된다.
 */
public record PostSearchRequest(
    String q,
    String author,
    @Min(1)
    Integer page,
    @Min(1) @Max(100)
    Integer size
) {
}

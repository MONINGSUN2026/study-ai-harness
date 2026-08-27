package com.testboard.backend.post.dto;

import com.testboard.backend.post.mapper.result.PostDetailProjection;

import java.time.OffsetDateTime;

/**
 * API-2 게시글 상세 응답 DTO.
 *
 * <p>작성자 정보는 공개 식별 정보만 포함하며 passwordHash 등 내부 정보는 제외한다.
 */
public record PostDetailResponse(
    Long postKey,
    String title,
    String content,
    Long authorUserKey,
    String authorUsername,
    String authorDisplayName,
    OffsetDateTime createdAt,
    OffsetDateTime updatedAt
) {
    public static PostDetailResponse from(PostDetailProjection post) {
        return new PostDetailResponse(
            post.getPostKey(),
            post.getTitle(),
            post.getContent(),
            post.getAuthorUserKey(),
            post.getAuthorUsername(),
            post.getAuthorDisplayName(),
            post.getCreatedAt(),
            post.getUpdatedAt()
        );
    }
}

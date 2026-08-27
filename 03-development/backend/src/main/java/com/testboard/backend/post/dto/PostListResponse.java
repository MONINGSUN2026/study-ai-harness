package com.testboard.backend.post.dto;

import com.testboard.backend.post.mapper.result.PostListProjection;

import java.time.OffsetDateTime;

/**
 * API-1 게시글 목록 항목 응답 DTO.
 *
 * <p>본문과 비밀번호 해시는 목록 응답에 포함하지 않는다.
 */
public record PostListResponse(
    Long postKey,
    String title,
    Long authorUserKey,
    String authorUsername,
    String authorDisplayName,
    OffsetDateTime createdAt,
    OffsetDateTime updatedAt
) {
    public static PostListResponse from(PostListProjection post) {
        return new PostListResponse(
            post.getPostKey(),
            post.getTitle(),
            post.getAuthorUserKey(),
            post.getAuthorUsername(),
            post.getAuthorDisplayName(),
            post.getCreatedAt(),
            post.getUpdatedAt()
        );
    }
}

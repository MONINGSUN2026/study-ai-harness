package com.testboard.backend.post.mapper.result;

import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;

/**
 * API-2, API-3용 게시글 상세 조인 조회 결과.
 *
 * <p>작성자 공개 정보만 포함하며 PASSWORD_HASH는 조회하지 않는다.
 */
@Getter
@NoArgsConstructor
public class PostDetailProjection {

    private Long postKey;
    private String title;
    private String content;
    private Long authorUserKey;
    private String authorUsername;
    private String authorDisplayName;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}

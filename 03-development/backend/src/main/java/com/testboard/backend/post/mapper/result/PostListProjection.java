package com.testboard.backend.post.mapper.result;

import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;

/**
 * API-1 목록 조인 조회 결과.
 *
 * <p>TB_POST row 자체가 아닌 작성자 공개 정보를 결합한 조회 전용 projection이다.
 */
@Getter
@NoArgsConstructor
public class PostListProjection {

    private Long postKey;
    private String title;
    private Long authorUserKey;
    private String authorUsername;
    private String authorDisplayName;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}

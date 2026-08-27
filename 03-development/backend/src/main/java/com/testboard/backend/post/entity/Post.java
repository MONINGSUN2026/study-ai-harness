package com.testboard.backend.post.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;

/**
 * TB_POST row 매핑 entity.
 */
@Getter
@NoArgsConstructor
public class Post {

    private Long postKey;
    private String title;
    private String content;
    private Long userKey;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;

    public Post(String title, String content, Long userKey) {
        this.title = title;
        this.content = content;
        this.userKey = userKey;
    }
}

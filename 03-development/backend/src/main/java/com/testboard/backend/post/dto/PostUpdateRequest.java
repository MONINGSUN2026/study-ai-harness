package com.testboard.backend.post.dto;

import com.fasterxml.jackson.annotation.JsonAnySetter;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * API-4 게시글 수정 요청 DTO.
 *
 * <p>작성자 식별자와 권한은 요청에서 받지 않고 인증 principal과 기존 게시글 작성자로만 검증한다.
 */
public record PostUpdateRequest(
    @NotBlank
    @Size(max = 200)
    String title,

    @NotBlank
    String content
) {
    /**
     * API-4 계약에 없는 JSON field는 전역 ObjectMapper 정책과 무관하게 요청 경계에서 거부한다.
     */
    @JsonAnySetter
    public void rejectUnknownField(String fieldName, Object ignoredValue) {
        throw new IllegalArgumentException("허용되지 않은 요청 필드입니다: " + fieldName);
    }
}

package com.testboard.backend.auth.dto;

import jakarta.validation.constraints.Size;

/**
 * 개인정보 수정 요청 DTO.
 *
 * <p>각 필드는 선택적으로 수정할 수 있으며, 두 필드가 모두 비어 있는 요청은
 * service 레이어에서 거부한다.
 */
public record ProfileUpdateRequest(
    @Size(min = 1, max = 100)
    String displayName,

    @Size(min = 8, max = 100)
    String newPassword
) {
}

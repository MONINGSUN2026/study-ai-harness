package com.testboard.backend.post.service;

import com.testboard.backend.common.exception.BusinessException;
import com.testboard.backend.common.exception.ErrorCode;
import com.testboard.backend.common.security.AuthUser;
import com.testboard.backend.post.mapper.PostMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.authority.AuthorityUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PostServiceTest {

    @Mock
    private PostMapper postMapper;

    @InjectMocks
    private PostService postService;

    @Test
    @DisplayName("일반 사용자는 서비스 직접 호출로 게시글을 삭제할 수 없고 mapper를 호출하지 않는다")
    void delete_regularUser_throwsForbiddenWithoutCallingMapper() {
        AuthUser requester = authUser("ROLE_USER");

        assertThatThrownBy(() -> postService.delete(1L, requester))
            .isInstanceOf(BusinessException.class)
            .satisfies(exception -> assertThat(((BusinessException) exception).getErrorCode())
                .isEqualTo(ErrorCode.FORBIDDEN));

        verify(postMapper, never()).delete(1L);
    }

    @Test
    @DisplayName("인증 객체가 없으면 서비스 직접 호출로 게시글을 삭제할 수 없고 mapper를 호출하지 않는다")
    void delete_nullRequester_throwsForbiddenWithoutCallingMapper() {
        assertThatThrownBy(() -> postService.delete(1L, null))
            .isInstanceOf(BusinessException.class)
            .satisfies(exception -> assertThat(((BusinessException) exception).getErrorCode())
                .isEqualTo(ErrorCode.FORBIDDEN));

        verify(postMapper, never()).delete(1L);
    }

    @Test
    @DisplayName("관리자는 서비스 계층 권한 검사를 통과하여 정상적으로 게시글을 삭제한다")
    void delete_admin_callsMapper() {
        AuthUser requester = authUser("ROLE_ADMIN");
        when(postMapper.delete(1L)).thenReturn(1);

        postService.delete(1L, requester);

        verify(postMapper).delete(1L);
    }

    @Test
    @DisplayName("관리자의 삭제 대상 게시글이 없으면 기존 NOT_FOUND를 반환한다")
    void delete_adminMissingPost_throwsNotFound() {
        AuthUser requester = authUser("ROLE_ADMIN");
        when(postMapper.delete(1L)).thenReturn(0);

        assertThatThrownBy(() -> postService.delete(1L, requester))
            .isInstanceOf(BusinessException.class)
            .satisfies(exception -> assertThat(((BusinessException) exception).getErrorCode())
                .isEqualTo(ErrorCode.NOT_FOUND));

        verify(postMapper).delete(1L);
    }

    private AuthUser authUser(String authority) {
        return new AuthUser(
            1L,
            "tester",
            "Tester",
            "password-hash",
            AuthorityUtils.createAuthorityList(authority)
        );
    }
}

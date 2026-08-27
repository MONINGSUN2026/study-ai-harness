package com.testboard.backend.post.service;

import com.testboard.backend.common.exception.BusinessException;
import com.testboard.backend.common.exception.ErrorCode;
import com.testboard.backend.common.security.AuthUser;
import com.testboard.backend.post.dto.PostListPage;
import com.testboard.backend.post.dto.PostSearchRequest;
import com.testboard.backend.post.mapper.PostMapper;
import com.testboard.backend.post.mapper.result.PostListProjection;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.authority.AuthorityUtils;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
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

    @Test
    @DisplayName("search는 검색 조건과 페이지네이션 메타를 포함한 목록 페이지를 반환한다")
    void search_returnsPageWithItemsAndPaginationMeta() {
        PostSearchRequest request = new PostSearchRequest("스프링", "alice", 2, 5);
        PostListProjection projection = mock(PostListProjection.class);
        when(postMapper.findAll("스프링", "alice", 5, 5)).thenReturn(List.of(projection));
        when(postMapper.countAll("스프링", "alice")).thenReturn(6L);

        PostListPage page = postService.search(request);

        assertThat(page.items()).hasSize(1);
        assertThat(page.totalCount()).isEqualTo(6);
        assertThat(page.page()).isEqualTo(2);
        assertThat(page.size()).isEqualTo(5);
        assertThat(page.totalPages()).isEqualTo(2);
        verify(postMapper).findAll("스프링", "alice", 5, 5);
        verify(postMapper).countAll("스프링", "alice");
    }

    @Test
    @DisplayName("search는 null page/size를 기본값 1/10으로 정규화한다")
    void search_nullPageAndSize_defaultsTo1And10() {
        PostSearchRequest request = new PostSearchRequest(null, null, null, null);
        when(postMapper.findAll(null, null, 0, 10)).thenReturn(List.of());
        when(postMapper.countAll(null, null)).thenReturn(0L);

        PostListPage page = postService.search(request);

        assertThat(page.page()).isEqualTo(1);
        assertThat(page.size()).isEqualTo(10);
        assertThat(page.totalPages()).isEqualTo(0);
        verify(postMapper).findAll(null, null, 0, 10);
    }

    @Test
    @DisplayName("search는 size가 100을 초과하면 100으로 제한한다")
    void search_sizeOver100_clampedTo100() {
        PostSearchRequest request = new PostSearchRequest(null, null, 1, 200);
        when(postMapper.findAll(null, null, 0, 100)).thenReturn(List.of());
        when(postMapper.countAll(null, null)).thenReturn(0L);

        PostListPage page = postService.search(request);

        assertThat(page.size()).isEqualTo(100);
        verify(postMapper).findAll(null, null, 0, 100);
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

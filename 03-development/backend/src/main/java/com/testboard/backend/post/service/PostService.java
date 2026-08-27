package com.testboard.backend.post.service;

import com.testboard.backend.common.exception.BusinessException;
import com.testboard.backend.common.exception.ErrorCode;
import com.testboard.backend.common.security.AuthUser;
import com.testboard.backend.common.security.AdminOnly;
import com.testboard.backend.common.security.SecurityRoles;
import com.testboard.backend.post.dto.PostCreateRequest;
import com.testboard.backend.post.dto.PostDetailResponse;
import com.testboard.backend.post.dto.PostListPage;
import com.testboard.backend.post.dto.PostListResponse;
import com.testboard.backend.post.dto.PostSearchRequest;
import com.testboard.backend.post.dto.PostUpdateRequest;
import com.testboard.backend.post.entity.Post;
import com.testboard.backend.post.mapper.PostMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 게시글 조회, 작성, 수정 및 삭제 service.
 */
@Service
@Transactional(readOnly = true)
public class PostService {

    private static final int DEFAULT_PAGE_SIZE = 10;
    private static final int MAX_PAGE_SIZE = 100;

    private final PostMapper postMapper;

    public PostService(PostMapper postMapper) {
        this.postMapper = postMapper;
    }

    /**
     * 검색 조건과 페이지네이션 메타 정보를 포함한 게시글 목록 페이지를 반환한다.
     *
     * <p>page/size가 null이거나 범위를 벗어나면 기본값으로 정규화한다.
     * 페이지는 1부터 시작하며 size는 1~100 사이로 제한한다.
     */
    public PostListPage search(PostSearchRequest request) {
        int page = request.page() == null || request.page() < 1 ? 1 : request.page();
        int size = request.size() == null || request.size() < 1 ? DEFAULT_PAGE_SIZE : Math.min(request.size(), MAX_PAGE_SIZE);
        int offset = (page - 1) * size;
        List<PostListResponse> items = postMapper.findAll(request.q(), request.author(), offset, size)
            .stream()
            .map(PostListResponse::from)
            .toList();
        long totalCount = postMapper.countAll(request.q(), request.author());
        int totalPages = size == 0 ? 0 : (int) Math.ceil((double) totalCount / size);
        return new PostListPage(items, totalCount, page, size, totalPages);
    }

    /**
     * 게시글 상세와 작성자의 공개 정보를 반환한다.
     */
    public PostDetailResponse findByPostKey(Long postKey) {
        return postMapper.findDetailByPostKey(postKey)
            .map(PostDetailResponse::from)
            .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND));
    }

    /**
     * 인증 사용자를 작성자로 하여 게시글을 저장하고 공개 상세 정보를 반환한다.
     */
    @Transactional
    public PostDetailResponse create(AuthUser author, PostCreateRequest request) {
        Post post = new Post(request.title(), request.content(), author.getUserKey());
        postMapper.insert(post);
        return postMapper.findDetailByPostKey(post.getPostKey())
            .map(PostDetailResponse::from)
            .orElseThrow(() -> new IllegalStateException("생성된 게시글을 찾을 수 없습니다"));
    }

    /**
     * 작성자 본인의 게시글 제목과 본문을 수정한다.
     */
    @Transactional
    public PostDetailResponse update(Long postKey, AuthUser author, PostUpdateRequest request) {
        PostDetailResponse post = findByPostKey(postKey);
        if (!post.authorUserKey().equals(author.getUserKey())) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }

        postMapper.update(postKey, request.title(), request.content());
        return postMapper.findDetailByPostKey(postKey)
            .map(PostDetailResponse::from)
            .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND));
    }

    /**
     * 관리자 권한을 통과한 요청의 게시글을 삭제한다.
     */
    @Transactional
    @AdminOnly
    public void delete(Long postKey, AuthUser requester) {
        if (requester == null || requester.getAuthorities().stream()
            .noneMatch(authority -> SecurityRoles.ROLE_ADMIN.equals(authority.getAuthority()))) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }

        if (postMapper.delete(postKey) == 0) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }
    }
}

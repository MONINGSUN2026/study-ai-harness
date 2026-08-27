package com.testboard.backend.post.controller;

import com.testboard.backend.common.response.ApiResponse;
import com.testboard.backend.common.security.AuthUser;
import com.testboard.backend.post.dto.PostCreateRequest;
import com.testboard.backend.post.dto.PostDetailResponse;
import com.testboard.backend.post.dto.PostListPage;
import com.testboard.backend.post.dto.PostSearchRequest;
import com.testboard.backend.post.dto.PostUpdateRequest;
import com.testboard.backend.post.service.PostService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * API-1 목록 조회, API-2 상세 조회, API-3 작성, API-4 수정, API-5 삭제 controller.
 */
@RestController
@RequestMapping("/api/posts")
public class PostController {

    private final PostService postService;

    public PostController(PostService postService) {
        this.postService = postService;
    }

    @GetMapping
    public ApiResponse<PostListPage> findAll(@Valid @ModelAttribute PostSearchRequest request) {
        return ApiResponse.ok(postService.search(request));
    }

    @GetMapping("/{postId}")
    public ApiResponse<PostDetailResponse> findByPostKey(@PathVariable Long postId) {
        return ApiResponse.ok(postService.findByPostKey(postId));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<PostDetailResponse>> create(
        @AuthenticationPrincipal AuthUser authUser,
        @Valid @RequestBody PostCreateRequest request
    ) {
        PostDetailResponse response = postService.create(authUser, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(response));
    }

    @PutMapping("/{postId}")
    public ApiResponse<PostDetailResponse> update(
        @PathVariable Long postId,
        @AuthenticationPrincipal AuthUser authUser,
        @Valid @RequestBody PostUpdateRequest request
    ) {
        return ApiResponse.ok(postService.update(postId, authUser, request));
    }

    @DeleteMapping("/{postId}")
    public ApiResponse<Void> delete(
        @PathVariable Long postId,
        @AuthenticationPrincipal AuthUser authUser
    ) {
        postService.delete(postId, authUser);
        return ApiResponse.ok();
    }
}

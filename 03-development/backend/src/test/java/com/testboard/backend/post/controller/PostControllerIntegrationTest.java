package com.testboard.backend.post.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.testboard.backend.common.security.AuthUser;
import com.testboard.backend.post.dto.PostCreateRequest;
import com.testboard.backend.post.dto.PostUpdateRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import java.time.OffsetDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * API-1 목록, API-2 상세, API-3 작성, API-4 수정, API-5 삭제 통합 테스트.
 *
 * <p>실제 SecurityFilterChain, MyBatis mapper, H2 데이터베이스를 함께 사용해
 * 비로그인 공개 조회, 인증 작성·수정, 관리자 삭제, 권한·입력 검증, 응답의 민감 정보 제외를 검증한다.
 */
@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:postlisttestdb;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password="
})
@AutoConfigureMockMvc
class PostControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @AfterEach
    void cleanup() {
        jdbcTemplate.execute("DELETE FROM TB_POST");
        jdbcTemplate.execute("DELETE FROM TB_USER");
    }

    @Test
    @DisplayName("API-1 비로그인 사용자는 최신 게시글 순의 공개 목록을 조회할 수 있다")
    void findAll_unauthenticated_returnsPostsWithPublicAuthorInfo() throws Exception {
        Long aliceUserKey = insertUser("alice_01", "Alice");
        Long bobUserKey = insertUser("bob_02", "Bob");
        insertPost("첫 번째 게시글", "첫 번째 본문", aliceUserKey);
        insertPost("두 번째 게시글", "두 번째 본문", bobUserKey);

        mockMvc.perform(get("/api/posts"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value("OK"))
            .andExpect(jsonPath("$.message").value("success"))
            .andExpect(jsonPath("$.data.items.length()").value(2))
            .andExpect(jsonPath("$.data.totalCount").value(2))
            .andExpect(jsonPath("$.data.page").value(1))
            .andExpect(jsonPath("$.data.size").value(10))
            .andExpect(jsonPath("$.data.totalPages").value(1))
            .andExpect(jsonPath("$.data.items[0].title").value("두 번째 게시글"))
            .andExpect(jsonPath("$.data.items[0].authorUserKey").value(bobUserKey))
            .andExpect(jsonPath("$.data.items[0].authorUsername").value("bob_02"))
            .andExpect(jsonPath("$.data.items[0].authorDisplayName").value("Bob"))
            .andExpect(jsonPath("$.data.items[0].postKey").isNumber())
            .andExpect(jsonPath("$.data.items[0].createdAt").exists())
            .andExpect(jsonPath("$.data.items[0].updatedAt").exists())
            .andExpect(jsonPath("$.data.items[0].content").doesNotExist())
            .andExpect(jsonPath("$.data.items[0].passwordHash").doesNotExist())
            .andExpect(jsonPath("$.data.items[1].title").value("첫 번째 게시글"));
    }

    @Test
    @DisplayName("API-1 게시글이 없으면 빈 목록을 200 OK로 반환한다")
    void findAll_noPosts_returnsEmptyList() throws Exception {
        mockMvc.perform(get("/api/posts"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value("OK"))
            .andExpect(jsonPath("$.data.items").isArray())
            .andExpect(jsonPath("$.data.items").isEmpty())
            .andExpect(jsonPath("$.data.totalCount").value(0));
    }

    @Test
    @DisplayName("API-1 q 키워드는 제목·본문에 매칭되는 게시글만 반환한다")
    void findAll_searchByQ_returnsOnlyMatchingPosts() throws Exception {
        Long aliceUserKey = insertUser("alice_01", "Alice");
        insertPost("스프링 입문", "스프링 기초 내용", aliceUserKey);
        insertPost("JPA 정리", "스프링 데이터 JPA 활용", aliceUserKey);
        insertPost("일기", "오늘 날씨 맑음", aliceUserKey);

        mockMvc.perform(get("/api/posts").param("q", "스프링"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.items.length()").value(2))
            .andExpect(jsonPath("$.data.totalCount").value(2))
            .andExpect(jsonPath("$.data.items[?(@.title == '스프링 입문')]").exists())
            .andExpect(jsonPath("$.data.items[?(@.title == 'JPA 정리')]").exists())
            .andExpect(jsonPath("$.data.items[?(@.title == '일기')]").doesNotExist());
    }

    @Test
    @DisplayName("API-1 author 키워드는 작성자 username·displayName에 매칭되는 게시글만 반환한다")
    void findAll_searchByAuthor_returnsOnlyMatchingPosts() throws Exception {
        Long aliceUserKey = insertUser("alice_01", "Alice");
        Long bobUserKey = insertUser("bob_02", "Bob");
        insertPost("앨리스 글", "앨리스 본문", aliceUserKey);
        insertPost("밥 글", "밥 본문", bobUserKey);

        mockMvc.perform(get("/api/posts").param("author", "alice"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.items.length()").value(1))
            .andExpect(jsonPath("$.data.totalCount").value(1))
            .andExpect(jsonPath("$.data.items[0].title").value("앨리스 글"))
            .andExpect(jsonPath("$.data.items[0].authorUsername").value("alice_01"));
    }

    @Test
    @DisplayName("API-1 q와 author를 동시에 주면 두 조건을 모두 만족하는 게시글만 반환한다")
    void findAll_searchByQAndAuthor_returnsOnlyPostsMatchingBoth() throws Exception {
        Long aliceUserKey = insertUser("alice_01", "Alice");
        Long bobUserKey = insertUser("bob_02", "Bob");
        insertPost("스프링 정리", "스프링 본문", aliceUserKey);
        insertPost("스프링 메모", "스프링 메모 본문", bobUserKey);
        insertPost("일기", "오늘 날씨 맑음", aliceUserKey);

        mockMvc.perform(get("/api/posts").param("q", "스프링").param("author", "alice"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.items.length()").value(1))
            .andExpect(jsonPath("$.data.totalCount").value(1))
            .andExpect(jsonPath("$.data.items[0].title").value("스프링 정리"))
            .andExpect(jsonPath("$.data.items[0].authorUsername").value("alice_01"));
    }

    @Test
    @DisplayName("API-1 조건에 매칭되는 게시글이 없으면 빈 items와 totalCount 0을 반환한다")
    void findAll_noMatch_returnsEmptyItems() throws Exception {
        Long aliceUserKey = insertUser("alice_01", "Alice");
        insertPost("스프링 입문", "스프링 기초", aliceUserKey);

        mockMvc.perform(get("/api/posts").param("q", "존재하지않는키워드"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.items").isEmpty())
            .andExpect(jsonPath("$.data.totalCount").value(0))
            .andExpect(jsonPath("$.data.totalPages").value(0));
    }

    @Test
    @DisplayName("API-1 size로 페이지를 나누어 반환하고 totalCount·totalPages를 계산한다")
    void findAll_pagination_returnsCorrectPageAndTotalPages() throws Exception {
        Long aliceUserKey = insertUser("alice_01", "Alice");
        insertPost("첫 번째", "본문1", aliceUserKey);
        insertPost("두 번째", "본문2", aliceUserKey);
        insertPost("세 번째", "본문3", aliceUserKey);

        mockMvc.perform(get("/api/posts").param("size", "2").param("page", "1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.items.length()").value(2))
            .andExpect(jsonPath("$.data.totalCount").value(3))
            .andExpect(jsonPath("$.data.page").value(1))
            .andExpect(jsonPath("$.data.size").value(2))
            .andExpect(jsonPath("$.data.totalPages").value(2));

        mockMvc.perform(get("/api/posts").param("size", "2").param("page", "2"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.items.length()").value(1))
            .andExpect(jsonPath("$.data.totalCount").value(3))
            .andExpect(jsonPath("$.data.page").value(2))
            .andExpect(jsonPath("$.data.size").value(2))
            .andExpect(jsonPath("$.data.totalPages").value(2));
    }

    @Test
    @DisplayName("API-1 파라미터가 없으면 page=1 size=10 기본값을 적용한다")
    void findAll_defaultValues_page1Size10() throws Exception {
        Long aliceUserKey = insertUser("alice_01", "Alice");
        insertPost("첫 번째", "본문1", aliceUserKey);

        mockMvc.perform(get("/api/posts"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.page").value(1))
            .andExpect(jsonPath("$.data.size").value(10));
    }

    @Test
    @DisplayName("API-1 page=0은 422 VALIDATION_FAILED를 반환한다")
    void findAll_invalidPage_returns422() throws Exception {
        mockMvc.perform(get("/api/posts").param("page", "0"))
            .andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.code").value("REQ-4220"))
            .andExpect(jsonPath("$.details.page").exists());
    }

    @Test
    @DisplayName("API-1 size=200은 422 VALIDATION_FAILED를 반환한다")
    void findAll_invalidSize_returns422() throws Exception {
        mockMvc.perform(get("/api/posts").param("size", "200"))
            .andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.code").value("REQ-4220"))
            .andExpect(jsonPath("$.details.size").exists());
    }

    @Test
    @DisplayName("API-2 비로그인 사용자는 게시글 본문과 작성자 공개 정보를 조회할 수 있다")
    void findByPostKey_unauthenticated_returnsPostDetailWithPublicAuthorInfo() throws Exception {
        Long userKey = insertUser("alice_01", "Alice");
        Long postKey = insertPost("상세 게시글", "상세 본문", userKey);

        mockMvc.perform(get("/api/posts/{postId}", postKey))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value("OK"))
            .andExpect(jsonPath("$.message").value("success"))
            .andExpect(jsonPath("$.data.postKey").value(postKey))
            .andExpect(jsonPath("$.data.title").value("상세 게시글"))
            .andExpect(jsonPath("$.data.content").value("상세 본문"))
            .andExpect(jsonPath("$.data.authorUserKey").value(userKey))
            .andExpect(jsonPath("$.data.authorUsername").value("alice_01"))
            .andExpect(jsonPath("$.data.authorDisplayName").value("Alice"))
            .andExpect(jsonPath("$.data.createdAt").exists())
            .andExpect(jsonPath("$.data.updatedAt").exists())
            .andExpect(jsonPath("$.data.passwordHash").doesNotExist());
    }

    @Test
    @DisplayName("API-2 존재하지 않는 게시글을 조회하면 404 NOT_FOUND를 반환한다")
    void findByPostKey_missingPost_returns404() throws Exception {
        mockMvc.perform(get("/api/posts/{postId}", 9999))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.code").value("REQ-4040"))
            .andExpect(jsonPath("$.message").value("리소스를 찾을 수 없습니다"));
    }

    @Test
    @DisplayName("API-3 인증 사용자는 자신의 userKey로 게시글을 작성하고 201 상세 응답을 받는다")
    void create_authenticatedUser_returns201WithPublicPostDetail() throws Exception {
        Long authorUserKey = insertUser("alice_01", "Alice");
        PostCreateRequest request = new PostCreateRequest("새 게시글", "새 게시글 본문");

        mockMvc.perform(post("/api/posts")
                .with(authenticatedUser(authorUserKey, "alice_01", "Alice"))
                .contentType("application/json")
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.code").value("OK"))
            .andExpect(jsonPath("$.data.postKey").isNumber())
            .andExpect(jsonPath("$.data.title").value("새 게시글"))
            .andExpect(jsonPath("$.data.content").value("새 게시글 본문"))
            .andExpect(jsonPath("$.data.authorUserKey").value(authorUserKey))
            .andExpect(jsonPath("$.data.authorUsername").value("alice_01"))
            .andExpect(jsonPath("$.data.authorDisplayName").value("Alice"))
            .andExpect(jsonPath("$.data.passwordHash").doesNotExist());

        Integer createdPostCount = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM TB_POST WHERE TITLE = ? AND CONTENT = ? AND USER_KEY = ?",
            Integer.class,
            "새 게시글", "새 게시글 본문", authorUserKey
        );
        assertThat(createdPostCount).isEqualTo(1);
    }

    @Test
    @DisplayName("API-3 비로그인 작성 요청은 401 UNAUTHORIZED를 반환한다")
    void create_unauthenticatedUser_returns401() throws Exception {
        mockMvc.perform(post("/api/posts")
                .contentType("application/json")
                .content("{\"title\":\"새 게시글\",\"content\":\"새 게시글 본문\"}"))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.code").value("AUTH-4010"));
    }

    @Test
    @DisplayName("API-3 200자를 초과한 title 요청은 422 VALIDATION_FAILED를 반환한다")
    void create_titleTooLong_returns422() throws Exception {
        Long authorUserKey = insertUser("alice_01", "Alice");
        String title = "a".repeat(201);

        mockMvc.perform(post("/api/posts")
                .with(authenticatedUser(authorUserKey, "alice_01", "Alice"))
                .contentType("application/json")
                .content("{\"title\":\"" + title + "\",\"content\":\"본문\"}"))
            .andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.code").value("REQ-4220"))
            .andExpect(jsonPath("$.details.title").exists());
    }

    @Test
    @DisplayName("API-3 빈 content 요청은 422 VALIDATION_FAILED를 반환한다")
    void create_blankContent_returns422() throws Exception {
        Long authorUserKey = insertUser("alice_01", "Alice");

        mockMvc.perform(post("/api/posts")
                .with(authenticatedUser(authorUserKey, "alice_01", "Alice"))
                .contentType("application/json")
                .content("{\"title\":\"제목\",\"content\":\"  \"}"))
            .andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.code").value("REQ-4220"))
            .andExpect(jsonPath("$.details.content").exists());
    }

    @Test
    @DisplayName("API-3 userKey와 role 같은 허용되지 않은 JSON field는 400으로 거부하고 게시글을 작성하지 않는다")
    void create_unknownWriteFields_returns400WithoutPersistingPost() throws Exception {
        Long authorUserKey = insertUser("alice_01", "Alice");

        mockMvc.perform(post("/api/posts")
                .with(authenticatedUser(authorUserKey, "alice_01", "Alice"))
                .contentType("application/json")
                .content("{\"title\":\"새 게시글\",\"content\":\"새 게시글 본문\",\"userKey\":999,\"role\":\"ADMIN\"}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value("REQ-4000"));

        Integer postCount = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM TB_POST",
            Integer.class
        );
        assertThat(postCount).isZero();
    }

    @Test
    @DisplayName("API-4 작성자는 게시글을 수정하고 갱신된 공개 상세 정보를 받는다")
    void update_author_returns200WithUpdatedPostDetail() throws Exception {
        Long authorUserKey = insertUser("alice_01", "Alice");
        Long postKey = insertPost("수정 전 제목", "수정 전 본문", authorUserKey);
        OffsetDateTime initialUpdatedAt = OffsetDateTime.parse("2000-01-01T00:00:00Z");
        jdbcTemplate.update(
            "UPDATE TB_POST SET UPDATED_AT = ? WHERE POST_KEY = ?",
            initialUpdatedAt,
            postKey
        );
        PostUpdateRequest request = new PostUpdateRequest("수정 후 제목", "수정 후 본문");

        mockMvc.perform(put("/api/posts/{postId}", postKey)
                .with(authenticatedUser(authorUserKey, "alice_01", "Alice"))
                .contentType("application/json")
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value("OK"))
            .andExpect(jsonPath("$.data.postKey").value(postKey))
            .andExpect(jsonPath("$.data.title").value("수정 후 제목"))
            .andExpect(jsonPath("$.data.content").value("수정 후 본문"))
            .andExpect(jsonPath("$.data.authorUserKey").value(authorUserKey))
            .andExpect(jsonPath("$.data.passwordHash").doesNotExist());

        OffsetDateTime updatedAt = jdbcTemplate.queryForObject(
            "SELECT UPDATED_AT FROM TB_POST WHERE POST_KEY = ?",
            OffsetDateTime.class,
            postKey
        );
        assertThat(updatedAt).isAfter(initialUpdatedAt);
    }

    @Test
    @DisplayName("API-4 비작성자 수정 요청은 403 FORBIDDEN을 반환하고 기존 게시글을 유지한다")
    void update_nonAuthor_returns403WithoutChangingPost() throws Exception {
        Long authorUserKey = insertUser("alice_01", "Alice");
        Long otherUserKey = insertUser("bob_02", "Bob");
        Long postKey = insertPost("기존 제목", "기존 본문", authorUserKey);

        mockMvc.perform(put("/api/posts/{postId}", postKey)
                .with(authenticatedUser(otherUserKey, "bob_02", "Bob"))
                .contentType("application/json")
                .content("{\"title\":\"변경 제목\",\"content\":\"변경 본문\"}"))
            .andExpect(status().isForbidden())
            .andExpect(jsonPath("$.code").value("AUTH-4030"));

        String[] persistedPost = jdbcTemplate.queryForObject(
            "SELECT TITLE, CONTENT FROM TB_POST WHERE POST_KEY = ?",
            (resultSet, rowNumber) -> new String[]{resultSet.getString("TITLE"), resultSet.getString("CONTENT")},
            postKey
        );
        assertThat(persistedPost).containsExactly("기존 제목", "기존 본문");
    }

    @Test
    @DisplayName("API-4 존재하지 않는 게시글 수정 요청은 404 NOT_FOUND를 반환한다")
    void update_missingPost_returns404() throws Exception {
        Long authorUserKey = insertUser("alice_01", "Alice");

        mockMvc.perform(put("/api/posts/{postId}", 9999)
                .with(authenticatedUser(authorUserKey, "alice_01", "Alice"))
                .contentType("application/json")
                .content("{\"title\":\"수정 제목\",\"content\":\"수정 본문\"}"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.code").value("REQ-4040"));
    }

    @Test
    @DisplayName("API-4 비로그인 수정 요청은 401 UNAUTHORIZED를 반환한다")
    void update_unauthenticatedUser_returns401() throws Exception {
        mockMvc.perform(put("/api/posts/{postId}", 9999)
                .contentType("application/json")
                .content("{\"title\":\"수정 제목\",\"content\":\"수정 본문\"}"))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.code").value("AUTH-4010"));
    }

    @Test
    @DisplayName("API-4 잘못된 title과 content 요청은 422 VALIDATION_FAILED를 반환한다")
    void update_invalidTitleAndContent_returns422() throws Exception {
        Long authorUserKey = insertUser("alice_01", "Alice");
        Long postKey = insertPost("기존 제목", "기존 본문", authorUserKey);
        String title = "a".repeat(201);

        mockMvc.perform(put("/api/posts/{postId}", postKey)
                .with(authenticatedUser(authorUserKey, "alice_01", "Alice"))
                .contentType("application/json")
                .content("{\"title\":\"" + title + "\",\"content\":\"  \"}"))
            .andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.code").value("REQ-4220"))
            .andExpect(jsonPath("$.details.title").exists())
            .andExpect(jsonPath("$.details.content").exists());
    }

    @Test
    @DisplayName("API-4 허용되지 않은 JSON field는 400으로 거부하고 게시글을 수정하지 않는다")
    void update_unknownFields_returns400WithoutChangingPost() throws Exception {
        Long authorUserKey = insertUser("alice_01", "Alice");
        Long postKey = insertPost("기존 제목", "기존 본문", authorUserKey);

        mockMvc.perform(put("/api/posts/{postId}", postKey)
                .with(authenticatedUser(authorUserKey, "alice_01", "Alice"))
                .contentType("application/json")
                .content("{\"title\":\"변경 제목\",\"content\":\"변경 본문\",\"role\":\"ADMIN\"}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value("REQ-4000"));

        String title = jdbcTemplate.queryForObject(
            "SELECT TITLE FROM TB_POST WHERE POST_KEY = ?",
            String.class,
            postKey
        );
        assertThat(title).isEqualTo("기존 제목");
    }

    @Test
    @DisplayName("API-5 관리자는 게시글을 삭제하고 200 OK를 받는다")
    void delete_admin_returns200AndRemovesPost() throws Exception {
        Long authorUserKey = insertUser("alice_01", "Alice");
        Long adminUserKey = insertUser("admin_01", "Admin", "ADMIN");
        Long postKey = insertPost("삭제할 제목", "삭제할 본문", authorUserKey);

        mockMvc.perform(delete("/api/posts/{postId}", postKey)
                .with(authenticatedUser(adminUserKey, "admin_01", "Admin", "ADMIN")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value("OK"))
            .andExpect(jsonPath("$.message").value("success"));

        Integer postCount = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM TB_POST WHERE POST_KEY = ?",
            Integer.class,
            postKey
        );
        assertThat(postCount).isZero();
    }

    @Test
    @DisplayName("API-5 일반 로그인 사용자의 삭제 요청은 403 FORBIDDEN을 반환하고 게시글을 유지한다")
    void delete_regularUserOwnPost_returns403WithoutRemovingPost() throws Exception {
        Long authorUserKey = insertUser("alice_01", "Alice");
        Long postKey = insertPost("기존 제목", "기존 본문", authorUserKey);

        mockMvc.perform(delete("/api/posts/{postId}", postKey)
                .with(authenticatedUser(authorUserKey, "alice_01", "Alice")))
            .andExpect(status().isForbidden())
            .andExpect(jsonPath("$.code").value("AUTH-4030"));

        Integer postCount = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM TB_POST WHERE POST_KEY = ?",
            Integer.class,
            postKey
        );
        assertThat(postCount).isEqualTo(1);
    }

    @Test
    @DisplayName("API-5 비로그인 삭제 요청은 401 UNAUTHORIZED를 반환한다")
    void delete_unauthenticatedUser_returns401() throws Exception {
        mockMvc.perform(delete("/api/posts/{postId}", 9999))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.code").value("AUTH-4010"));
    }

    @Test
    @DisplayName("API-5 존재하지 않는 게시글 삭제 요청은 404 NOT_FOUND를 반환한다")
    void delete_missingPost_returns404() throws Exception {
        Long adminUserKey = insertUser("admin_01", "Admin", "ADMIN");

        mockMvc.perform(delete("/api/posts/{postId}", 9999)
                .with(authenticatedUser(adminUserKey, "admin_01", "Admin", "ADMIN")))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.code").value("REQ-4040"));
    }

    private Long insertUser(String username, String displayName) {
        return insertUser(username, displayName, "USER");
    }

    private Long insertUser(String username, String displayName, String role) {
        jdbcTemplate.update(
            "INSERT INTO TB_USER (USERNAME, PASSWORD_HASH, DISPLAY_NAME, ROLE) VALUES (?, ?, ?, ?)",
            username, "sensitive-password-hash", displayName, role
        );
        return jdbcTemplate.queryForObject(
            "SELECT USER_KEY FROM TB_USER WHERE USERNAME = ?",
            Long.class,
            username
        );
    }

    private Long insertPost(String title, String content, Long userKey) {
        jdbcTemplate.update(
            "INSERT INTO TB_POST (TITLE, CONTENT, USER_KEY) VALUES (?, ?, ?)",
            title, content, userKey
        );
        return jdbcTemplate.queryForObject(
            "SELECT POST_KEY FROM TB_POST WHERE TITLE = ? AND USER_KEY = ?",
            Long.class,
            title, userKey
        );
    }

    private RequestPostProcessor authenticatedUser(Long userKey, String username, String displayName) {
        return authenticatedUser(userKey, username, displayName, "USER");
    }

    private RequestPostProcessor authenticatedUser(Long userKey, String username, String displayName, String role) {
        AuthUser authUser = new AuthUser(
            userKey,
            username,
            displayName,
            "sensitive-password-hash",
            AuthorityUtils.createAuthorityList("ROLE_" + role)
        );
        return user(authUser);
    }
}

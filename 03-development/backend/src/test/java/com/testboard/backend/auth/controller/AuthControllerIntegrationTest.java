package com.testboard.backend.auth.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.testboard.backend.auth.dto.LoginRequest;
import com.testboard.backend.auth.dto.SignupRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import jakarta.servlet.http.HttpSession;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * AuthController 통합 테스트 (API-6 회원가입, API-7 로그인).
 *
 * <p><strong>profile 설계 관련:</strong>
 * AuthController, UserDetailsServiceImpl, SecurityConfig.authenticationManager 는 모두
 * {@code @Profile("!test")} 로 test 컨텍스트에서 비활성화되어 있다. 본 테스트는
 * {@code @ActiveProfiles("test")} 를 사용하지 않고, application.yml 만 로드한 뒤
 * property override 로 H2 datasource 를 지정한다. 이를 통해 SecurityConfig.securityFilterChain 과
 * AuthController, UserDetailsServiceImpl 이 활성화된 상태에서 실제 HTTP 요청을 검증한다.
 *
 * <p><strong>DB schema:</strong> {@code src/test/resources/schema.sql} 이 Spring Boot 의
 * embedded DB 자동 초기화로 적용되어 TB_USER, TB_POST 가 생성된다.
 *
 * <p><strong>test isolation:</strong> 각 테스트 후 {@code DELETE FROM TB_USER} 로 정리한다.
 *
 * <p>test name 은 DEV-SPEC-002 §10 "조건, 행위, 기대 결과" 규칙을 따른다.
 */
@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:authtestdb;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password="
})
@AutoConfigureMockMvc
class AuthControllerIntegrationTest {

    /** Spring Security 가 session 에 SecurityContext 를 저장할 때 사용하는 attribute key. */
    private static final String SPRING_SECURITY_CONTEXT_ATTR = "SPRING_SECURITY_CONTEXT";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * test 전용 configuration.
     *
     * <p><strong>결함 우회:</strong> Spring Boot 3.3.5 는
     * {@link SecurityContextRepository} 를 자동 빈으로 노출하지 않는다. 그러나
     * {@link com.testboard.backend.auth.controller.AuthController#login(LoginRequest, jakarta.servlet.http.HttpServletRequest)}
     * 가 이 빈을 생성자 주입으로 받고 있어 컨텍스트 부팅이 실패한다.
     *
     * <p>test 에서만 {@link HttpSessionSecurityContextRepository} 를 제공하여 컨텍스트를 부팅 가능하게 한다.
     * production 코드 자체의 결함({@code SecurityConfig} 에 명시적 {@code SecurityContextRepository} 빈 부재)은
     * 후속 결함 보고 항목으로 분리한다.
     */

    @AfterEach
    void cleanup() {
        jdbcTemplate.execute("DELETE FROM TB_USER");
    }

    // ===== API-6 signup =====

    @Test
    @DisplayName("API-6 정상 signup 요청은 201 Created 와 userKey/role=USER 응답을 반환한다")
    void signup_validRequest_returns201WithUserInfo() throws Exception {
        SignupRequest req = new SignupRequest("alice_01", "Password1!", "Alice");

        mockMvc.perform(post("/api/auth/signup")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.code").value("OK"))
            .andExpect(jsonPath("$.data.username").value("alice_01"))
            .andExpect(jsonPath("$.data.displayName").value("Alice"))
            .andExpect(jsonPath("$.data.role").value("USER"))
            .andExpect(jsonPath("$.data.userKey").isNumber());
    }

    @Test
    @DisplayName("API-6 중복 username 으로 signup 하면 409 CONFLICT 를 반환한다")
    void signup_duplicateUsername_returns409() throws Exception {
        jdbcTemplate.update(
            "INSERT INTO TB_USER (USERNAME, PASSWORD_HASH, DISPLAY_NAME, ROLE) VALUES (?, ?, ?, ?)",
            "alice_01", "hashed", "Alice", "USER"
        );

        SignupRequest req = new SignupRequest("alice_01", "Password1!", "Alice");

        mockMvc.perform(post("/api/auth/signup")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.code").value("REQ-4090"));
    }

    @Test
    @DisplayName("API-6 잘못된 형식의 username 으로 signup 하면 422 VALIDATION_FAILED 와 details 를 반환한다")
    void signup_invalidUsernameFormat_returns422WithDetails() throws Exception {
        SignupRequest req = new SignupRequest("alice@home", "Password1!", "Alice");

        mockMvc.perform(post("/api/auth/signup")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
            .andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.code").value("REQ-4220"))
            .andExpect(jsonPath("$.details.username").exists());
    }

    @Test
    @DisplayName("API-6 8자 미만 password 로 signup 하면 422 VALIDATION_FAILED 와 details 를 반환한다")
    void signup_shortPassword_returns422WithDetails() throws Exception {
        SignupRequest req = new SignupRequest("alice_01", "short", "Alice");

        mockMvc.perform(post("/api/auth/signup")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
            .andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.code").value("REQ-4220"))
            .andExpect(jsonPath("$.details.password").exists());
    }

    // ===== API-7 login =====

    @Test
    @DisplayName("API-7 정상 login 요청은 200 OK 응답과 인증된 세션을 생성한다")
    void login_validCredentials_returns200AndChangesSessionIdWithAuthenticatedContext() throws Exception {
        String hashed = passwordEncoder.encode("Password1!");
        jdbcTemplate.update(
            "INSERT INTO TB_USER (USERNAME, PASSWORD_HASH, DISPLAY_NAME, ROLE) VALUES (?, ?, ?, ?)",
            "alice_01", hashed, "Alice", "USER"
        );

        LoginRequest req = new LoginRequest("alice_01", "Password1!");
        MockHttpSession existingSession = new MockHttpSession();
        String previousSessionId = existingSession.getId();

        MvcResult result = mockMvc.perform(post("/api/auth/login")
                .session(existingSession)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value("OK"))
            .andExpect(jsonPath("$.data.username").value("alice_01"))
            .andExpect(jsonPath("$.data.displayName").value("Alice"))
            .andExpect(jsonPath("$.data.role").value("USER"))
            .andReturn();

        HttpSession session = result.getRequest().getSession(false);
        assertThat(session).isNotNull();
        assertThat(session.getId()).isNotEqualTo(previousSessionId);
        assertThat(session.getAttribute(SPRING_SECURITY_CONTEXT_ATTR)).isNotNull();
    }

    @Test
    @DisplayName("API-7 잘못된 password 로 login 하면 401 UNAUTHORIZED 를 반환한다")
    void login_wrongPassword_returns401() throws Exception {
        String hashed = passwordEncoder.encode("Password1!");
        jdbcTemplate.update(
            "INSERT INTO TB_USER (USERNAME, PASSWORD_HASH, DISPLAY_NAME, ROLE) VALUES (?, ?, ?, ?)",
            "alice_01", hashed, "Alice", "USER"
        );

        LoginRequest req = new LoginRequest("alice_01", "WrongPassword");

        MvcResult result = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.code").value("AUTH-4010"))
            .andReturn();

        assertThat(result.getRequest().getSession(false)).isNull();
    }

    @Test
    @DisplayName("API-7 존재하지 않는 username 으로 login 하면 401 UNAUTHORIZED 를 반환한다")
    void login_unknownUsername_returns401() throws Exception {
        LoginRequest req = new LoginRequest("ghost", "Password1!");

        MvcResult result = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.code").value("AUTH-4010"))
            .andReturn();

        assertThat(result.getRequest().getSession(false)).isNull();
    }

    @Test
    @DisplayName("API-7 blank username 으로 login 하면 422 VALIDATION_FAILED 와 details 를 반환한다")
    void login_blankUsername_returns422WithDetails() throws Exception {
        LoginRequest req = new LoginRequest("", "Password1!");

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
            .andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.code").value("REQ-4220"))
            .andExpect(jsonPath("$.details.username").exists());
    }

    // ===== API-8 logout =====

    @Test
    @DisplayName("API-8 인증된 logout 요청은 200 OK를 반환하고 세션을 무효화한다")
    void logout_authenticatedUser_invalidatesSession() throws Exception {
        String hashed = passwordEncoder.encode("Password1!");
        jdbcTemplate.update(
            "INSERT INTO TB_USER (USERNAME, PASSWORD_HASH, DISPLAY_NAME, ROLE) VALUES (?, ?, ?, ?)",
            "alice_01", hashed, "Alice", "USER"
        );

        LoginRequest req = new LoginRequest("alice_01", "Password1!");
        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
            .andExpect(status().isOk())
            .andReturn();

        MockHttpSession authenticatedSession = (MockHttpSession) loginResult.getRequest().getSession(false);
        assertThat(authenticatedSession).isNotNull();

        mockMvc.perform(post("/api/auth/logout").session(authenticatedSession))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value("OK"))
            .andExpect(jsonPath("$.message").value("success"));

        assertThat(authenticatedSession.isInvalid()).isTrue();
        mockMvc.perform(get("/api/auth/me").session(authenticatedSession))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.code").value("AUTH-4010"));
    }

    @Test
    @DisplayName("API-8 비로그인 logout 요청은 401 UNAUTHORIZED를 반환한다")
    void logout_unauthenticatedUser_returns401() throws Exception {
        mockMvc.perform(post("/api/auth/logout"))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.code").value("AUTH-4010"));
    }

    // ===== API-9 me =====

    @Test
    @DisplayName("API-9 인증된 me 요청은 최신 사용자 정보를 반환한다")
    void me_authenticatedUser_returnsCurrentUser() throws Exception {
        String hashed = passwordEncoder.encode("Password1!");
        jdbcTemplate.update(
            "INSERT INTO TB_USER (USERNAME, PASSWORD_HASH, DISPLAY_NAME, ROLE) VALUES (?, ?, ?, ?)",
            "alice_01", hashed, "Alice", "USER"
        );

        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new LoginRequest("alice_01", "Password1!"))))
            .andExpect(status().isOk())
            .andReturn();
        MockHttpSession session = (MockHttpSession) loginResult.getRequest().getSession(false);
        assertThat(session).isNotNull();

        mockMvc.perform(get("/api/auth/me").session(session))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value("OK"))
            .andExpect(jsonPath("$.data.username").value("alice_01"))
            .andExpect(jsonPath("$.data.displayName").value("Alice"))
            .andExpect(jsonPath("$.data.role").value("USER"))
            .andExpect(jsonPath("$.data.passwordHash").doesNotExist());
    }

    @Test
    @DisplayName("API-9 비로그인 me 요청은 401 UNAUTHORIZED를 반환한다")
    void me_unauthenticatedUser_returns401() throws Exception {
        mockMvc.perform(get("/api/auth/me"))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.code").value("AUTH-4010"));
    }

    @Test
    @DisplayName("API-9 세션 사용자가 DB에서 삭제되면 401 UNAUTHORIZED를 반환한다")
    void me_missingUser_returns401() throws Exception {
        String hashed = passwordEncoder.encode("Password1!");
        jdbcTemplate.update(
            "INSERT INTO TB_USER (USERNAME, PASSWORD_HASH, DISPLAY_NAME, ROLE) VALUES (?, ?, ?, ?)",
            "alice_01", hashed, "Alice", "USER"
        );

        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new LoginRequest("alice_01", "Password1!"))))
            .andExpect(status().isOk())
            .andReturn();
        MockHttpSession session = (MockHttpSession) loginResult.getRequest().getSession(false);
        assertThat(session).isNotNull();

        jdbcTemplate.update("DELETE FROM TB_USER WHERE USERNAME = ?", "alice_01");

        mockMvc.perform(get("/api/auth/me").session(session))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.code").value("AUTH-4010"));
    }


    // ===== 개인정보 수정 =====

    @Test
    @DisplayName("displayName 수정은 200 OK와 최신 사용자 정보를 반환한다")
    void updateMe_displayName_returnsUpdatedUser() throws Exception {
        String hashed = passwordEncoder.encode("Password1!");
        jdbcTemplate.update(
            "INSERT INTO TB_USER (USERNAME, PASSWORD_HASH, DISPLAY_NAME, ROLE) VALUES (?, ?, ?, ?)",
            "alice_01", hashed, "Alice", "USER"
        );

        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new LoginRequest("alice_01", "Password1!"))))
            .andExpect(status().isOk())
            .andReturn();
        MockHttpSession session = (MockHttpSession) loginResult.getRequest().getSession(false);
        assertThat(session).isNotNull();

        mockMvc.perform(patch("/api/auth/me")
                .session(session)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"displayName\":\"Alice Updated\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.username").value("alice_01"))
            .andExpect(jsonPath("$.data.userKey").isNumber())
            .andExpect(jsonPath("$.data.displayName").value("Alice Updated"))
            .andExpect(jsonPath("$.data.passwordHash").doesNotExist());

        mockMvc.perform(get("/api/auth/me").session(session))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.displayName").value("Alice Updated"));
    }

    @Test
    @DisplayName("newPassword 수정은 BCrypt hash를 새 값으로 저장한다")
    void updateMe_newPassword_storesNewBcryptHash() throws Exception {
        String oldHash = passwordEncoder.encode("Password1!");
        jdbcTemplate.update(
            "INSERT INTO TB_USER (USERNAME, PASSWORD_HASH, DISPLAY_NAME, ROLE) VALUES (?, ?, ?, ?)",
            "alice_01", oldHash, "Alice", "USER"
        );

        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new LoginRequest("alice_01", "Password1!"))))
            .andExpect(status().isOk())
            .andReturn();
        MockHttpSession session = (MockHttpSession) loginResult.getRequest().getSession(false);
        assertThat(session).isNotNull();

        mockMvc.perform(patch("/api/auth/me")
                .session(session)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"newPassword\":\"NewPassword1!\"}"))
            .andExpect(status().isOk());

        String newHash = jdbcTemplate.queryForObject(
            "SELECT PASSWORD_HASH FROM TB_USER WHERE USERNAME = ?",
            String.class,
            "alice_01"
        );
        assertThat(newHash).isNotEqualTo(oldHash);
        assertThat(passwordEncoder.matches("NewPassword1!", newHash)).isTrue();
    }

    @Test
    @DisplayName("displayName과 newPassword 동시 수정은 두 값을 모두 변경한다")
    void updateMe_bothFields_updatesBothValues() throws Exception {
        String oldHash = passwordEncoder.encode("Password1!");
        jdbcTemplate.update(
            "INSERT INTO TB_USER (USERNAME, PASSWORD_HASH, DISPLAY_NAME, ROLE) VALUES (?, ?, ?, ?)",
            "alice_01", oldHash, "Alice", "USER"
        );

        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new LoginRequest("alice_01", "Password1!"))))
            .andExpect(status().isOk())
            .andReturn();
        MockHttpSession session = (MockHttpSession) loginResult.getRequest().getSession(false);
        assertThat(session).isNotNull();

        mockMvc.perform(patch("/api/auth/me")
                .session(session)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"displayName\":\"Alice Both\",\"newPassword\":\"NewPassword1!\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.data.displayName").value("Alice Both"));

        String[] values = jdbcTemplate.queryForObject(
            "SELECT DISPLAY_NAME, PASSWORD_HASH FROM TB_USER WHERE USERNAME = ?",
            (rs, rowNum) -> new String[]{rs.getString("DISPLAY_NAME"), rs.getString("PASSWORD_HASH")},
            "alice_01"
        );
        assertThat(values[0]).isEqualTo("Alice Both");
        assertThat(passwordEncoder.matches("NewPassword1!", values[1])).isTrue();
    }

    @Test
    @DisplayName("변경 필드가 없는 개인정보 수정 요청은 422를 반환한다")
    void updateMe_emptyRequest_returns422() throws Exception {
        String hashed = passwordEncoder.encode("Password1!");
        jdbcTemplate.update(
            "INSERT INTO TB_USER (USERNAME, PASSWORD_HASH, DISPLAY_NAME, ROLE) VALUES (?, ?, ?, ?)",
            "alice_01", hashed, "Alice", "USER"
        );

        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new LoginRequest("alice_01", "Password1!"))))
            .andExpect(status().isOk())
            .andReturn();
        MockHttpSession session = (MockHttpSession) loginResult.getRequest().getSession(false);
        assertThat(session).isNotNull();

        mockMvc.perform(patch("/api/auth/me")
                .session(session)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
            .andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.code").value("REQ-4220"));
    }

    @Test
    @DisplayName("잘못된 개인정보 수정 값은 422를 반환한다")
    void updateMe_invalidFields_returns422() throws Exception {
        String hashed = passwordEncoder.encode("Password1!");
        jdbcTemplate.update(
            "INSERT INTO TB_USER (USERNAME, PASSWORD_HASH, DISPLAY_NAME, ROLE) VALUES (?, ?, ?, ?)",
            "alice_01", hashed, "Alice", "USER"
        );

        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new LoginRequest("alice_01", "Password1!"))))
            .andExpect(status().isOk())
            .andReturn();
        MockHttpSession session = (MockHttpSession) loginResult.getRequest().getSession(false);
        assertThat(session).isNotNull();

        mockMvc.perform(patch("/api/auth/me")
                .session(session)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"displayName\":\"\",\"newPassword\":\"short\"}"))
            .andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.code").value("REQ-4220"));
    }

    @Test
    @DisplayName("비로그인 개인정보 수정 요청은 401을 반환한다")
    void updateMe_unauthenticated_returns401() throws Exception {
        mockMvc.perform(patch("/api/auth/me")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"displayName\":\"Alice Updated\"}"))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.code").value("AUTH-4010"));
    }

}

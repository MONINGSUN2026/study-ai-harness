package com.testboard.backend.common.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.testboard.backend.common.exception.ErrorCode;
import com.testboard.backend.common.response.ErrorResponse;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.authentication.session.ChangeSessionIdAuthenticationStrategy;
import org.springframework.security.web.authentication.session.SessionAuthenticationStrategy;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;

import java.io.IOException;
import java.time.LocalDateTime;

/**
 * Spring Security 설정 (DEV-SPEC-001 §3).
 *
 * <p>Spring Security는 인증/인가의 단일 진입점으로 사용한다.
 * controller/service 레이어에 보안 규칙을 흩어 두지 않고, 본 클래스에서 URL 매트릭스로
 * 권한을 선언하고, 작성자 본인 여부 등 세분화된 검증은 도메인 레이어에서
 * SecurityContext의 Authentication을 통해 수행한다.
 *
 * <p>응답 형식은 다른 controller 응답과 동일한 {@link ErrorResponse}를 사용하며,
 * stack trace / SQL / token / session id / 내부 경로 / 민감 정보는
 * 어떤 경우에도 응답에 포함하지 않는다 (DEV-SPEC-001 §4).
 *
 * <p><strong>CSRF</strong>:
 * API 서버는 SPA/모바일 백엔드 역할을 수행하며, 브라우저 form-based 공격 대상이 아니다.
 * SameSite=Lax 쿠키 정책이 기본 적용되며, Cross-site POST는 SameSite에 의해 대부분 차단된다.
 * 따라서 CSRF 비활성화는 정책 결정에 의한 것이며, 추후 도메인에서 form-based 인증이 추가되면 재검토 필요하다.
 *
 * <p><strong>CORS</strong>:
 * 로컬 개발 시 frontend(:8012)와 backend(:8011)이 다른 포트에서 실행되므로
 * 브라우저 Same Origin Policy에 의해 CORS preflight가 차단될 수 있다.
 * 현재 CORS를 비활성화한 상태이며, 추후 production 배포 시 reverse proxy로 동일 출처로 통합하거나
 * 별도 CORS 설정을 추가하는 결정이 필요하다 (DEP-SPEC-001 §3 참고).
 *
 * <p>test profile 에서는 {@code @Profile("test")} 가 붙은
 * {@link #testSecurityFilterChain} 만 활성화되어 모든 요청을 permit 한다.
 * 이를 통해 {@code @WithMockUser} / {@code MockMvc} 기반 인가 테스트가 가능하다.
 *
 * <p><strong>인증 매니저</strong>:
 * 로그인은 controller에서 {@link AuthenticationManager}를 직접 호출하여 처리한다.
 * 본 설정은 {@link UserDetailsService} + {@link PasswordEncoder}로
 * DaoAuthenticationProvider를 구성하여 AuthenticationManager 빈으로 노출한다.
 */
@Configuration
public class SecurityConfig {

    private final ObjectMapper objectMapper;

    public SecurityConfig(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Bean
    @Profile("!test")
    public SecurityFilterChain securityFilterChain(
        HttpSecurity http,
        SecurityContextRepository securityContextRepository,
        SessionAuthenticationStrategy sessionAuthenticationStrategy
    ) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .httpBasic(AbstractHttpConfigurer::disable)
            .formLogin(AbstractHttpConfigurer::disable)
            .cors(AbstractHttpConfigurer::disable)
            .securityContext(securityContext -> securityContext
                .securityContextRepository(securityContextRepository)
                .requireExplicitSave(true)
            )
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
                .sessionAuthenticationStrategy(sessionAuthenticationStrategy)
            )
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/auth/signup", "/api/auth/login").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/posts", "/api/posts/*").permitAll()
                .requestMatchers("/actuator/health", "/actuator/info").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/posts").authenticated()
                .requestMatchers("/api/auth/logout", "/api/auth/me").authenticated()
                .requestMatchers(HttpMethod.PUT, "/api/posts/*").authenticated()
                .requestMatchers(HttpMethod.DELETE, "/api/posts/*").hasRole("ADMIN")
                .anyRequest().authenticated()
            )
            .exceptionHandling(exception -> exception
                .authenticationEntryPoint(authenticationEntryPoint())
                .accessDeniedHandler(accessDeniedHandler())
            );
        return http.build();
    }

    /**
     * test profile 전용 permit-all SecurityFilterChain.
     *
     * <p>application-test.yml 은 SecurityAutoConfiguration 을 exclude 하지 않으므로
     * test 컨텍스트에서도 본 클래스가 로드되며, {@code @Profile("test")} 가 붙은 본 빈이
     * 활성화되어 모든 요청을 permit 한다. 이를 통해 {@code @WithMockUser} / {@code MockMvc}
     * 기반의 인가 회귀 테스트가 가능하다.
     */
    @Bean
    @Profile("!test")
    public SecurityContextRepository securityContextRepository() {
        return new HttpSessionSecurityContextRepository();
    }

    @Bean
    @Profile("!test")
    public SessionAuthenticationStrategy sessionAuthenticationStrategy() {
        return new ChangeSessionIdAuthenticationStrategy();
    }

    @Bean
    @Profile("test")
    public SecurityFilterChain testSecurityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .authorizeHttpRequests(auth -> auth.anyRequest().permitAll());
        return http.build();
    }

    /**
     * AuthenticationManager 빈.
     *
     * <p>{@link com.testboard.backend.auth.controller.AuthController#login}에서 직접 호출하여
     * username/password 검증을 위임한다. Spring Boot auto-configuration이 등록하는
     * {@link AuthenticationConfiguration}은 ApplicationContext의 {@link UserDetailsService}와
     * {@link PasswordEncoder}를 자동으로 DaoAuthenticationProvider에 주입한다.
     *
     * <p>test profile에서는 {@link UserDetailsService} 빈이 등록되지 않으므로 본 빈도 비활성화한다.
     * test 환경은 {@code testSecurityFilterChain}이 모든 요청을 permit 하므로 인증 매니저가 불필요하다.
     */
    @Bean
    @Profile("!test")
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    public AuthenticationEntryPoint authenticationEntryPoint() {
        return (request, response, authException) ->
            writeError(response, ErrorCode.UNAUTHORIZED);
    }

    @Bean
    public AccessDeniedHandler accessDeniedHandler() {
        return (request, response, accessDeniedException) ->
            writeError(response, ErrorCode.FORBIDDEN);
    }

    private void writeError(HttpServletResponse response, ErrorCode code) throws IOException {
        response.setStatus(code.getStatus().value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        ErrorResponse body = new ErrorResponse(
            code.getCode(),
            code.getDefaultMessage(),
            null,
            LocalDateTime.now()
        );
        objectMapper.writeValue(response.getWriter(), body);
    }
}

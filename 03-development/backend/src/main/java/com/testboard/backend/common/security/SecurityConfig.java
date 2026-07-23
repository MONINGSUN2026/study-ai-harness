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
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;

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
 * <p>test profile에서는 본 설정이 로드되지 않는다. application-test.yml이
 * SecurityAutoConfiguration을 exclude하므로 HttpSecurity 빈이 존재하지 않기 때문이다.
 * 보안 통합 테스트가 필요해지면 별도 test config를 작성한다.
 */
@Configuration
@Profile("!test")
public class SecurityConfig {

    private final ObjectMapper objectMapper;

    public SecurityConfig(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .httpBasic(AbstractHttpConfigurer::disable)
            .formLogin(AbstractHttpConfigurer::disable)
            .cors(AbstractHttpConfigurer::disable)
            .sessionManagement(session -> session
                .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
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

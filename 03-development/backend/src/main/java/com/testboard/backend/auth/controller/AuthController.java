package com.testboard.backend.auth.controller;

import com.testboard.backend.auth.dto.AuthUserResponse;
import com.testboard.backend.auth.dto.LoginRequest;
import com.testboard.backend.auth.dto.ProfileUpdateRequest;
import com.testboard.backend.auth.dto.SignupRequest;
import com.testboard.backend.auth.service.AuthService;
import com.testboard.backend.common.exception.BusinessException;
import com.testboard.backend.common.exception.ErrorCode;
import com.testboard.backend.common.response.ApiResponse;
import com.testboard.backend.common.security.AuthUser;
import com.testboard.backend.entity.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.security.web.authentication.session.SessionAuthenticationStrategy;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * API-6(회원가입), API-7(로그인) controller.
 *
 * <p>로그인 성공 시 {@link SecurityContextHolder}에 인증 정보를 저장하고,
 * {@link SecurityContextRepository}를 통해 {@code HttpSession}에 동기화한다.
 * Spring Security 설정은 {@code SessionCreationPolicy.IF_REQUIRED} 이므로
 * 세션은 최초 인증 시점에 자동 생성된다.
 *
 * <p>{@link org.springframework.security.core.AuthenticationException}이 controller 레이어에서
 * 던져지면 {@code GlobalExceptionHandler}가 {@code ErrorCode.UNAUTHORIZED}로 매핑한다.
 *
 * <p>{@code @Profile("!test")} 으로 test 컨텍스트에서는 비활성화된다. test 환경은
 * {@link com.testboard.backend.common.security.SecurityConfig#testSecurityFilterChain}이
 * 모든 요청을 permit 하고 인증 매니저도 등록되지 않으므로, 본 controller의 의존성
 * (AuthenticationManager)이 충족되지 않는다.
 */
@RestController
@RequestMapping("/api/auth")
@Profile("!test")
public class AuthController {

    private final AuthService authService;
    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository;
    private final SessionAuthenticationStrategy sessionAuthenticationStrategy;

    public AuthController(
        AuthService authService,
        AuthenticationManager authenticationManager,
        SecurityContextRepository securityContextRepository,
        SessionAuthenticationStrategy sessionAuthenticationStrategy
    ) {
        this.authService = authService;
        this.authenticationManager = authenticationManager;
        this.securityContextRepository = securityContextRepository;
        this.sessionAuthenticationStrategy = sessionAuthenticationStrategy;
    }

    @PostMapping("/signup")
    public ResponseEntity<ApiResponse<AuthUserResponse>> signup(@Valid @RequestBody SignupRequest request) {
        AuthUserResponse response = authService.signup(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(response));
    }

    @PostMapping("/login")
    public ApiResponse<AuthUserResponse> login(
        @Valid @RequestBody LoginRequest request,
        HttpServletRequest httpRequest,
        HttpServletResponse httpResponse
    ) {
        Authentication authentication = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.username(), request.password())
        );

        sessionAuthenticationStrategy.onAuthentication(authentication, httpRequest, httpResponse);
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        // IF_REQUIRED 정책에서도 세션에 즉시 동기화하여 같은 요청 안에서 후속 호출이 인증 컨텍스트를 보존하도록 한다.
        securityContextRepository.saveContext(context, httpRequest, httpResponse);

        AuthUser principal = (AuthUser) authentication.getPrincipal();
        // 인증 완료된 사용자이므로 username으로 다시 조회하여 userKey/displayName/role을 모두 가진 entity를 받는다.
        User user = authService.findByUsername(principal.getUsername())
            .orElseThrow(() -> new BusinessException(ErrorCode.UNAUTHORIZED, "인증 결과를 찾을 수 없습니다"));
        return ApiResponse.ok(AuthUserResponse.from(user));
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout(
        HttpServletRequest httpRequest,
        HttpServletResponse httpResponse,
        Authentication authentication
    ) {
        new SecurityContextLogoutHandler().logout(httpRequest, httpResponse, authentication);
        SecurityContextHolder.clearContext();
        return ApiResponse.ok();
    }

    @GetMapping("/me")
    public ApiResponse<AuthUserResponse> me(@AuthenticationPrincipal AuthUser authUser) {
        User user = authService.findByUserKey(authUser.getUserKey())
            .orElseThrow(() -> new BusinessException(ErrorCode.UNAUTHORIZED, "인증 결과를 찾을 수 없습니다"));
        return ApiResponse.ok(AuthUserResponse.from(user));
    }

    @PatchMapping("/me")
    public ApiResponse<AuthUserResponse> updateMe(
        @AuthenticationPrincipal AuthUser authUser,
        @Valid @RequestBody ProfileUpdateRequest request,
        HttpServletRequest httpRequest,
        HttpServletResponse httpResponse
    ) {
        User user = authService.updateProfile(authUser.getUserKey(), request);
        Authentication currentAuthentication = SecurityContextHolder.getContext().getAuthentication();
        AuthUser updatedPrincipal = new AuthUser(
            user.getUserKey(),
            user.getUsername(),
            user.getDisplayName(),
            user.getPasswordHash(),
            currentAuthentication.getAuthorities()
        );
        UsernamePasswordAuthenticationToken updatedAuthentication =
            new UsernamePasswordAuthenticationToken(
                updatedPrincipal,
                null,
                currentAuthentication.getAuthorities()
            );
        updatedAuthentication.setDetails(currentAuthentication.getDetails());
        SecurityContext updatedContext = SecurityContextHolder.createEmptyContext();
        updatedContext.setAuthentication(updatedAuthentication);
        SecurityContextHolder.setContext(updatedContext);
        securityContextRepository.saveContext(updatedContext, httpRequest, httpResponse);

        return ApiResponse.ok(AuthUserResponse.from(user));
    }

}

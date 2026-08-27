package com.testboard.backend.auth.service;

import com.testboard.backend.auth.dto.AuthUserResponse;
import com.testboard.backend.auth.dto.ProfileUpdateRequest;
import com.testboard.backend.auth.dto.SignupRequest;
import com.testboard.backend.common.exception.BusinessException;
import com.testboard.backend.common.exception.ErrorCode;
import com.testboard.backend.common.security.SecurityRoles;
import com.testboard.backend.entity.User;
import com.testboard.backend.mapper.auth.UserMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * auth 도메인 service.
 *
 * <p>회원가입(신규 row 등록)과 username 조회를 담당한다. 인증(비밀번호 검증)은
 * controller에서 {@code AuthenticationManager}에 위임하므로 본 service는 비밀번호
 * 검증 로직을 두지 않는다.
 */
@Service
@Transactional(readOnly = true)
public class AuthService {

    /** 신규 가입자의 기본 권한. */
    private static final String DEFAULT_ROLE = SecurityRoles.USER;

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserMapper userMapper, PasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * 회원가입. username 중복 시 {@link ErrorCode#CONFLICT}로 매핑되는 {@link BusinessException}을 던진다.
     */
    @Transactional
    public AuthUserResponse signup(SignupRequest request) {
        if (userMapper.findByUsername(request.username()).isPresent()) {
            throw new BusinessException(ErrorCode.CONFLICT, "이미 사용 중인 username입니다");
        }
        User user = new User(
            request.username(),
            passwordEncoder.encode(request.password()),
            request.displayName(),
            DEFAULT_ROLE
        );
        userMapper.insert(user);
        return AuthUserResponse.from(user);
    }

    /**
     * username으로 user 조회. {@link com.testboard.backend.common.security.UserDetailsServiceImpl}에서 사용.
     */
    public Optional<User> findByUsername(String username) {
        return userMapper.findByUsername(username);
    }

    /**
     * 인증 사용자 식별자로 최신 사용자 정보를 조회한다.
     */
    public Optional<User> findByUserKey(Long userKey) {
        return userMapper.findByUserKey(userKey);
    }

    /**
     * 로그인 사용자의 displayName/passwordHash를 선택적으로 수정한다.
     */
    @Transactional
    public User updateProfile(Long userKey, ProfileUpdateRequest request) {
        if (request.displayName() == null && request.newPassword() == null) {
            throw new BusinessException(ErrorCode.VALIDATION_FAILED, "변경할 개인정보가 없습니다");
        }

        String passwordHash = request.newPassword() == null
            ? null
            : passwordEncoder.encode(request.newPassword());
        int updatedRows = userMapper.updateProfile(userKey, request.displayName(), passwordHash);
        if (updatedRows == 0) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "인증 결과를 찾을 수 없습니다");
        }

        return userMapper.findByUserKey(userKey)
            .orElseThrow(() -> new BusinessException(ErrorCode.UNAUTHORIZED, "인증 결과를 찾을 수 없습니다"));
    }
}

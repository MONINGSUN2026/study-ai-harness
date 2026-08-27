package com.testboard.backend.common.security;

import com.testboard.backend.entity.User;
import com.testboard.backend.mapper.auth.UserMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * TB_USER 기반 {@link UserDetailsService} 구현.
 *
 * <p>{@link UserMapper}를 주입받아 username으로 row를 조회하고 {@link AuthUser}로 변환한다.
 * 조회 결과가 없으면 {@link UsernameNotFoundException}을 던지며, Spring Security의
 * DaoAuthenticationProvider는 이를 BadCredentialsException으로 변환한다.
 *
 * <p>{@code ROLE} 컬럼 값을 기반으로 authorities를 부여한다. {@code USER} → ROLE_USER,
 * 그 외(현재는 ADMIN) → ROLE_ADMIN. {@code ROLE_} prefix는 Spring Security 표현식 기준이다.
 *
 * <p>PII(개인정보) 노출 회피를 위해 username 원문은 로그에 남기지 않고 hashCode만 남긴다.
 * passwordHash는 외부로 노출되지 않는다.
 *
 * <p>{@code @Profile("!test")}로 test 컨텍스트에서는 본 빈이 등록되지 않아
 * 테스트 격리를 보장한다.
 */
@Service
@Profile("!test")
public class UserDetailsServiceImpl implements UserDetailsService {

    private static final Logger log = LoggerFactory.getLogger(UserDetailsServiceImpl.class);
    private final UserMapper userMapper;

    public UserDetailsServiceImpl(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userMapper.findByUsername(username)
            .orElseThrow(() -> {
                log.debug("user not found (username hash={})", username == null ? 0 : username.hashCode());
                return new UsernameNotFoundException("user not found");
            });

        String role = user.getRole();
        String authority = SecurityRoles.ADMIN.equals(role)
            ? SecurityRoles.ROLE_ADMIN
            : SecurityRoles.ROLE_USER;
        return new AuthUser(
            user.getUserKey(),
            user.getUsername(),
            user.getDisplayName(),
            user.getPasswordHash(),
            List.of(new SimpleGrantedAuthority(authority))
        );
    }
}

package com.testboard.backend.common.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * 사용자 조회 서비스 (스캐폴딩).
 *
 * 스캐폴딩 단계에서는 DB 조회를 수행하지 않으며, 후속 도메인(auth) 구현에서
 * user mapper를 주입하여 TB_USER를 조회하도록 교체한다.
 *
 * 현재 동작:
 * - 모든 username 조회 요청에 {@link UsernameNotFoundException}을 던진다.
 * - 이를 통해 인증이 필요한 endpoint는 anonymous로 진입하고 SecurityConfig의
 *   authentication entry point가 401을 반환한다.
 *
 * 후속 작업:
 * - auth.mapper.UserMapper 주입
 * - TB_USER 조회 후 AuthUser로 변환하여 반환
 * - ROLE 값에 따라 "ROLE_" prefix 부여하여 authorities 구성
 *
 * <p>{@code @Profile("!test")} 로 test 컨텍스트에서는 빈 자체가 등록되지 않는다.
 * test 환경에서 본 stub 이 활성화되면 인증 흐름이 항상 실패하므로 테스트 격리를 위해 분리한다.
 */
@Service
@Profile("!test")
public class UserDetailsServiceImpl implements UserDetailsService {

    private static final Logger log = LoggerFactory.getLogger(UserDetailsServiceImpl.class);

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // PII(개인정보) 노출 회피를 위해 username 원문 대신 hash 만 로그에 남긴다.
        log.debug("UserDetailsService is not yet implemented (username hash={})",
            username == null ? 0 : username.hashCode());
        throw new UsernameNotFoundException("not implemented");
    }
}

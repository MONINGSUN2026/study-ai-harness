package com.testboard.backend.common.security;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;

import java.util.Collection;

/**
 * 인증된 사용자 표현.
 *
 * Spring Security의 UserDetails를 그대로 노출하지 않고 도메인 식별자(USER_KEY)와
 * 표시명(DISPLAY_NAME)을 함께 보관한다. 컨트롤러/서비스에서
 * {@code @AuthenticationPrincipal AuthUser} 형태로 주입받아 사용한다.
 *
 * 비밀번호 해시는 부모 클래스(User)에 저장되며 외부로 노출하지 않는다.
 */
public class AuthUser extends User {

    private final Long userKey;
    private final String displayName;

    public AuthUser(
        Long userKey,
        String username,
        String displayName,
        String passwordHash,
        Collection<? extends GrantedAuthority> authorities
    ) {
        super(username, passwordHash, authorities);
        this.userKey = userKey;
        this.displayName = displayName;
    }

    public Long getUserKey() {
        return userKey;
    }

    public String getDisplayName() {
        return displayName;
    }
}

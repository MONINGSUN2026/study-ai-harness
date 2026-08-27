package com.testboard.backend.common.security;

/**
 * 데이터베이스 역할과 Spring Security 권한 상수.
 */
public final class SecurityRoles {

    public static final String ADMIN = "ADMIN";
    public static final String USER = "USER";
    public static final String ROLE_ADMIN = "ROLE_ADMIN";
    public static final String ROLE_USER = "ROLE_USER";

    private SecurityRoles() {
    }
}

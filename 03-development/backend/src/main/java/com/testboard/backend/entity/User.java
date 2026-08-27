package com.testboard.backend.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;

/**
 * TB_USER row 매핑 entity (DEV-SPEC-002 §3, DSN-SPEC-001 §4).
 *
 * <p>MyBatis 자동 매핑({@code mapUnderscoreToCamelCase=true})과 reflection field access에
 * 의존하므로 setter는 두지 않는다. passwordHash는 응답 DTO로 직접 전달하지 않는다.
 *
 * <p>application-{@code local} 외 환경(예: H2 in-memory test)에서도 동일 {@code OffsetDateTime}
 * 매핑이 동작한다. 단 test 환경에서 JDBC URL에 MODE=PostgreSQL이 포함되어야
 * {@code TIMESTAMPTZ} 결과가 정상적으로 반환된다 (application-test.yml 참조).
 */
@Getter
@NoArgsConstructor
public class User {

    private Long userKey;
    private String username;
    private String passwordHash;
    private String displayName;
    private String role;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;

    public User(String username, String passwordHash, String displayName, String role) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.displayName = displayName;
        this.role = role;
    }
}

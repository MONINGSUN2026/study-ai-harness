package com.testboard.backend.mapper.auth;

import com.testboard.backend.common.security.TestSecurityConfig;
import com.testboard.backend.entity.User;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * UserMapper 통합 테스트 (H2 in-memory DB, MODE=PostgreSQL).
 *
 * <p>TB_USER row 에 대한 insert/findByUsername 동작과 userKey 자동 채움, username UNIQUE 제약을 검증한다.
 *
 * <p>{@code @ActiveProfiles("test")} 상태에서는 AuthController 와 SecurityFilterChain 이 permit-all 이고
 * AuthController 는 {@code @Profile("!test")} 로 비활성화되어 있다. 본 테스트는 mapper 계층만 검증한다.
 *
 * <p>schema 는 {@code src/test/resources/schema.sql} 이 embedded DB 자동 초기화로 적용된다.
 */
@SpringBootTest
@ActiveProfiles("test")
@Import(TestSecurityConfig.class)
class UserMapperIntegrationTest {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @AfterEach
    void cleanup() {
        jdbcTemplate.execute("DELETE FROM TB_USER");
    }

    @Test
    @DisplayName("insert 후 생성된 USER_KEY 가 entity 에 자동 채워진다")
    void insert_generatesAndPopulatesUserKey() {
        User user = new User("alice_01", "hashed_pw", "Alice", "USER");

        userMapper.insert(user);

        assertThat(user.getUserKey()).isNotNull();
        assertThat(user.getUserKey()).isPositive();
    }

    @Test
    @DisplayName("findByUsername 은 저장된 row 의 모든 컬럼을 entity 로 매핑한다")
    void findByUsername_returnsAllColumnsMapped() {
        User user = new User("bob_02", "hashed_pw", "Bob", "USER");
        userMapper.insert(user);

        Optional<User> result = userMapper.findByUsername("bob_02");

        assertThat(result).isPresent();
        User found = result.get();
        assertThat(found.getUserKey()).isEqualTo(user.getUserKey());
        assertThat(found.getUsername()).isEqualTo("bob_02");
        assertThat(found.getPasswordHash()).isEqualTo("hashed_pw");
        assertThat(found.getDisplayName()).isEqualTo("Bob");
        assertThat(found.getRole()).isEqualTo("USER");
        assertThat(found.getCreatedAt()).isNotNull();
        assertThat(found.getUpdatedAt()).isNotNull();
    }

    @Test
    @DisplayName("findByUsername 은 존재하지 않는 username 에 대해 empty 를 반환한다")
    void findByUsername_unknown_returnsEmpty() {
        Optional<User> result = userMapper.findByUsername("ghost");

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("insert 는 USERNAME UNIQUE 제약을 위반하면 DataIntegrityViolationException 을 던진다")
    void insert_duplicateUsername_throwsDataIntegrityViolation() {
        User first = new User("alice_01", "h1", "Alice", "USER");
        User second = new User("alice_01", "h2", "Alice2", "USER");
        userMapper.insert(first);

        assertThatThrownBy(() -> userMapper.insert(second))
            .isInstanceOf(DataIntegrityViolationException.class);
    }
}

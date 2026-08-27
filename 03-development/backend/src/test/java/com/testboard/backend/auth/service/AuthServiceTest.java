package com.testboard.backend.auth.service;

import com.testboard.backend.auth.dto.AuthUserResponse;
import com.testboard.backend.auth.dto.SignupRequest;
import com.testboard.backend.common.exception.BusinessException;
import com.testboard.backend.common.exception.ErrorCode;
import com.testboard.backend.entity.User;
import com.testboard.backend.mapper.auth.UserMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * AuthService 단위 테스트.
 *
 * <p>UserMapper 와 PasswordEncoder 를 Mock 으로 대체하여 service 의 핵심 로직만 검증한다.
 * controller 의 AuthenticationManager 흐름은 AuthControllerIntegrationTest 에서 별도 검증한다.
 */
@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserMapper userMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthService authService;

    @Test
    @DisplayName("정상 signup 요청은 BCrypt hashed password 로 저장하고 응답 DTO 를 반환한다")
    void signup_validRequest_storesHashedPasswordAndReturnsDto() {
        SignupRequest req = new SignupRequest("alice_01", "Password1!", "Alice");
        when(userMapper.findByUsername("alice_01")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("Password1!")).thenReturn("hashed_value");

        AuthUserResponse response = authService.signup(req);

        assertThat(response.username()).isEqualTo("alice_01");
        assertThat(response.displayName()).isEqualTo("Alice");
        assertThat(response.role()).isEqualTo("USER");
        verify(userMapper).insert(any(User.class));
        verify(passwordEncoder).encode("Password1!");
    }

    @Test
    @DisplayName("중복 username signup 요청은 CONFLICT BusinessException 을 던지고 insert 는 호출되지 않는다")
    void signup_duplicateUsername_throwsConflictAndSkipsInsert() {
        SignupRequest req = new SignupRequest("alice_01", "Password1!", "Alice");
        User existing = new User("alice_01", "hashed", "Alice", "USER");
        when(userMapper.findByUsername("alice_01")).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> authService.signup(req))
            .isInstanceOf(BusinessException.class)
            .satisfies(ex -> {
                BusinessException be = (BusinessException) ex;
                assertThat(be.getErrorCode()).isEqualTo(ErrorCode.CONFLICT);
            });

        verify(userMapper, never()).insert(any(User.class));
    }

    @Test
    @DisplayName("findByUsername 은 mapper 결과를 그대로 Optional 로 반환한다 - 존재하는 username")
    void findByUsername_existing_returnsMappedUser() {
        User user = new User("alice_01", "hashed", "Alice", "USER");
        when(userMapper.findByUsername("alice_01")).thenReturn(Optional.of(user));

        Optional<User> result = authService.findByUsername("alice_01");

        assertThat(result).isPresent();
        assertThat(result.get().getUsername()).isEqualTo("alice_01");
    }

    @Test
    @DisplayName("findByUsername 은 mapper 결과를 그대로 Optional 로 반환한다 - 존재하지 않는 username")
    void findByUsername_unknown_returnsEmpty() {
        when(userMapper.findByUsername(anyString())).thenReturn(Optional.empty());

        Optional<User> result = authService.findByUsername("ghost");

        assertThat(result).isEmpty();
    }
}

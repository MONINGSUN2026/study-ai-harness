package com.testboard.backend.auth.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * API-6(SignupRequest), API-7(LoginRequest) 요청 DTO 의 Bean Validation 규칙 검증.
 *
 * <p>Spring 컨텍스트 없이 순수 Bean Validation(Jakarta) 만으로 검증한다.
 *
 * <p>검증 규칙 출처: SignupRequest.java, LoginRequest.java 의 jakarta.validation 어노테이션.
 * test name 은 DEV-SPEC-002 §10 "조건, 행위, 기대 결과" 규칙을 따른다.
 */
class RequestValidationTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void initValidator() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void closeValidator() {
        factory.close();
    }

    // ===== SignupRequest =====

    @Test
    @DisplayName("SignupRequest 정상 username/password/displayName 은 검증을 통과한다")
    void signup_validInput_passesValidation() {
        SignupRequest req = new SignupRequest("alice_01", "Password1!", "Alice");

        Set<ConstraintViolation<SignupRequest>> violations = validator.validate(req);

        assertThat(violations).isEmpty();
    }

    @Test
    @DisplayName("SignupRequest username 이 blank 이면 username 필드 위반이 발생한다")
    void signup_blankUsername_failsUsernameValidation() {
        SignupRequest req = new SignupRequest("", "Password1!", "Alice");

        Set<ConstraintViolation<SignupRequest>> violations = validator.validate(req);

        assertThat(violations).extracting(v -> v.getPropertyPath().toString())
            .contains("username");
    }

    @Test
    @DisplayName("SignupRequest username 이 4자 미만이면 username 필드 위반이 발생한다")
    void signup_shortUsername_failsUsernameValidation() {
        SignupRequest req = new SignupRequest("abc", "Password1!", "Alice");

        Set<ConstraintViolation<SignupRequest>> violations = validator.validate(req);

        assertThat(violations).extracting(v -> v.getPropertyPath().toString())
            .contains("username");
    }

    @Test
    @DisplayName("SignupRequest username 에 특수문자가 포함되면 username 필드 위반이 발생한다")
    void signup_invalidUsernamePattern_failsUsernameValidation() {
        SignupRequest req = new SignupRequest("alice@home", "Password1!", "Alice");

        Set<ConstraintViolation<SignupRequest>> violations = validator.validate(req);

        assertThat(violations).extracting(v -> v.getPropertyPath().toString())
            .contains("username");
    }

    @Test
    @DisplayName("SignupRequest password 가 8자 미만이면 password 필드 위반이 발생한다")
    void signup_shortPassword_failsPasswordValidation() {
        SignupRequest req = new SignupRequest("alice_01", "short", "Alice");

        Set<ConstraintViolation<SignupRequest>> violations = validator.validate(req);

        assertThat(violations).extracting(v -> v.getPropertyPath().toString())
            .contains("password");
    }

    @Test
    @DisplayName("SignupRequest displayName 이 blank 이면 displayName 필드 위반이 발생한다")
    void signup_blankDisplayName_failsDisplayNameValidation() {
        SignupRequest req = new SignupRequest("alice_01", "Password1!", "");

        Set<ConstraintViolation<SignupRequest>> violations = validator.validate(req);

        assertThat(violations).extracting(v -> v.getPropertyPath().toString())
            .contains("displayName");
    }

    // ===== LoginRequest =====

    @Test
    @DisplayName("LoginRequest 정상 username/password 는 검증을 통과한다")
    void login_validInput_passesValidation() {
        LoginRequest req = new LoginRequest("alice_01", "Password1!");

        Set<ConstraintViolation<LoginRequest>> violations = validator.validate(req);

        assertThat(violations).isEmpty();
    }

    @Test
    @DisplayName("LoginRequest username 이 blank 이면 username 필드 위반이 발생한다")
    void login_blankUsername_failsUsernameValidation() {
        LoginRequest req = new LoginRequest("", "Password1!");

        Set<ConstraintViolation<LoginRequest>> violations = validator.validate(req);

        assertThat(violations).extracting(v -> v.getPropertyPath().toString())
            .contains("username");
    }

    @Test
    @DisplayName("LoginRequest password 가 blank 이면 password 필드 위반이 발생한다")
    void login_blankPassword_failsPasswordValidation() {
        LoginRequest req = new LoginRequest("alice_01", "");

        Set<ConstraintViolation<LoginRequest>> violations = validator.validate(req);

        assertThat(violations).extracting(v -> v.getPropertyPath().toString())
            .contains("password");
    }
}

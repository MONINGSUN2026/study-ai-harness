package com.testboard.backend.common.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * 비밀번호 인코더 빈.
 *
 * BCrypt strength 기본값 10을 사용한다 (Spring Security 기본값과 동일).
 * strength 조정이 필요한 경우 운영 환경 정책 결정 이후 변경한다.
 */
@Configuration
public class PasswordEncoderConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
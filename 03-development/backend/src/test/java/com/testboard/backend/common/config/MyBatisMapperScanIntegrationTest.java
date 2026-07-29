package com.testboard.backend.common.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * {@link MyBatisConfig} 의 {@code @MapperScan(basePackages = "...")} 패키지 표기가
 * Spring {@code ClassPathBeanDefinitionScanner} 에서 정상 해석되는지를 검증하는 회귀 방지 테스트.
 *
 * <p>{@code ..} (재귀 매칭) 구문은 MyBatis 의 {@code type-aliases-package} 에서만 유효하며,
 * {@code @MapperScan} 의 {@code basePackages} 에서는 Spring 표준 패키지 표기(.) 만 허용된다.
 * 본 테스트는 컨텍스트 부팅 + MyBatisConfig 빈 등록 여부만 lightweight 로 확인한다.
 *
 * <p>실제 mapper 인터페이스(예: {@code auth.mapper.UserMapper}) 가 추가되는 시점에
 * {@code ApplicationContext.getBean(UserMapper.class)} 검증을 확장해야 한다.
 */
@SpringBootTest
@ActiveProfiles("test")
class MyBatisMapperScanIntegrationTest {

    @Autowired
    private ApplicationContext applicationContext;

    @Test
    void contextLoads() {
        assertThat(applicationContext).isNotNull();
    }

    @Test
    void mybatisConfigBeanIsRegistered() {
        assertThat(applicationContext.getBean(MyBatisConfig.class)).isNotNull();
    }
}

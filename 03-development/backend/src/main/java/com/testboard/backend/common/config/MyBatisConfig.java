package com.testboard.backend.common.config;

import org.mybatis.spring.annotation.MapperScan;
import org.mybatis.spring.boot.autoconfigure.MybatisProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * MyBatis Spring Boot 통합 설정.
 *
 * - Mapper 인터페이스는 com.testboard.backend..mapper 패키지 및 하위 패키지에서 스캔한다.
 * - mybatis-config.xml, type-aliases-package, mapper-locations는 application.yml의
 *   mybatis.* 프로퍼티로 주입되며, MybatisProperties를 활성화하여 바인딩한다.
 */
@Configuration
@MapperScan(basePackages = "com.testboard.backend..mapper")
@EnableConfigurationProperties(MybatisProperties.class)
public class MyBatisConfig {
}
package com.testboard.backend.common.config;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Configuration;

/**
 * MyBatis Spring Boot 통합 설정.
 *
 * <ul>
 *   <li>Mapper 인터페이스는 {@code com.testboard.backend.mapper} 패키지 및 그 하위
 *       패키지(예: {@code auth.mapper}, {@code post.mapper})에서 자동으로 스캔되어 빈으로 등록된다.</li>
 *   <li>{@code mybatis.mapper-locations}, {@code mybatis.type-aliases-package},
 *       {@code mybatis.config-location} 등 {@code mybatis.*} 프로퍼티는
 *       {@code MybatisAutoConfiguration} 이 자동으로 바인딩하므로 별도 선언이 필요 없다.</li>
 * </ul>
 *
 * <p><b>주의:</b> {@code @MapperScan(basePackages = "...")}의 {@code basePackages}는
 * Spring 표준 패키지 표기(. 으로 구분)를 사용한다. MyBatis의 {@code type-aliases-package}에서만
 * 유효한 {@code ..} (재귀 매칭) 구문은 이곳에서 사용하지 않는다.
 */
@Configuration
@MapperScan(basePackages = "com.testboard.backend.mapper")
public class MyBatisConfig {
}
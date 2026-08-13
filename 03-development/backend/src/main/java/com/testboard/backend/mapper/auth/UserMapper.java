package com.testboard.backend.mapper.auth;

import com.testboard.backend.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Optional;

/**
 * TB_USER 접근 매퍼 (DEV-SPEC-002 §3).
 *
 * <p>MyBatis 인터페이스이며 구현은 {@code classpath:mapper/auth/UserMapper.xml}에 둔다.
 * {@link com.testboard.backend.common.config.MyBatisConfig}의
 * {@code @MapperScan(basePackages = "com.testboard.backend.mapper")}로 자동 빈 등록된다.
 */
@Mapper
public interface UserMapper {

    /**
     * 회원가입: TB_USER에 row를 삽입하고 생성된 USER_KEY를 입력 entity의 {@code userKey}에 채워 넣는다.
     */
    int insert(User user);

    /**
     * username 단건 조회. 결과가 없으면 {@link Optional#empty()}를 반환한다.
     */
    Optional<User> findByUsername(String username);

    /**
     * 사용자 식별자로 단건 조회한다.
     */
    Optional<User> findByUserKey(Long userKey);

    /**
     * displayName 및 passwordHash를 선택적으로 수정한다.
     */
    int updateProfile(
        @Param("userKey") Long userKey,
        @Param("displayName") String displayName,
        @Param("passwordHash") String passwordHash
    );
}

package com.testboard.backend.post.mapper;

import com.testboard.backend.post.entity.Post;
import com.testboard.backend.post.mapper.result.PostDetailProjection;
import com.testboard.backend.post.mapper.result.PostListProjection;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Optional;

/**
 * TB_POST 접근 매퍼.
 */
@Mapper
public interface PostMapper {

    /**
     * 검색 키워드와 작성자 키워드로 필터링한 게시글 목록을
     * 최신 생성 순으로 지정한 페이지 범위만큼 조회한다.
     *
     * @param q      제목·본문 검색 키워드 (null/빈 문자열이면 조건 미적용)
     * @param author 작성자 username/displayName 검색 키워드 (null/빈 문자열이면 조건 미적용)
     * @param offset 조회 시작 오프셋 (0부터 시작)
     * @param size   조회할 건수
     */
    List<PostListProjection> findAll(
        @Param("q") String q,
        @Param("author") String author,
        @Param("offset") int offset,
        @Param("size") int size
    );

    /**
     * 검색 키워드와 작성자 키워드로 필터링한 게시글 전체 건수를 반환한다.
     *
     * @param q      제목·본문 검색 키워드 (null/빈 문자열이면 조건 미적용)
     * @param author 작성자 username/displayName 검색 키워드 (null/빈 문자열이면 조건 미적용)
     */
    long countAll(
        @Param("q") String q,
        @Param("author") String author
    );

    /**
     * 게시글 식별자로 작성자 공개 정보를 포함한 상세를 조회한다.
     */
    Optional<PostDetailProjection> findDetailByPostKey(Long postKey);

    /**
     * TB_POST에 게시글을 저장하고 생성된 POST_KEY를 입력 entity에 채운다.
     */
    int insert(Post post);

    /**
     * 작성자 정보는 유지한 채 제목, 본문, 수정 시각을 갱신한다.
     */
    int update(
        @Param("postKey") Long postKey,
        @Param("title") String title,
        @Param("content") String content
    );

    /**
     * 게시글 식별자로 TB_POST row를 삭제한다.
     */
    int delete(@Param("postKey") Long postKey);
}

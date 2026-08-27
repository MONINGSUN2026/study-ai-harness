"use client";

import { useEffect, useState } from "react";
import Link from "next/link";
import { useRouter, useSearchParams } from "next/navigation";

import { api, isApiError } from "@/lib/api";
import { useAuth } from "@/features/auth/auth-context";
import { isAuthenticated } from "@/features/auth/permissions";
import type { PostListPage } from "@/types";

/** 기본 페이지 번호. */
const DEFAULT_PAGE = 1;
/** 기본 페이지 크기. */
const DEFAULT_PAGE_SIZE = 10;

/**
 * UI-1 게시글 목록 화면 (클라이언트 컴포넌트).
 * useSearchParams로 q/author/page/size를 읽어 api.listPosts()를 호출하고
 * 검색 폼과 페이지네이션을 제공한다.
 * Next.js 16 프리렌더링 규칙에 따라 page.tsx의 Suspense 경계로 감싸진다.
 */
export default function PostsView() {
    const { user } = useAuth();
    const router = useRouter();
    const searchParams = useSearchParams();

    // URL 검색 파라미터에서 상태 추출.
    const q = searchParams.get("q") ?? "";
    const author = searchParams.get("author") ?? "";
    const pageParam = searchParams.get("page");
    const page = pageParam
        ? parseInt(pageParam, 10) || DEFAULT_PAGE
        : DEFAULT_PAGE;
    const sizeParam = searchParams.get("size");
    const size = sizeParam
        ? parseInt(sizeParam, 10) || DEFAULT_PAGE_SIZE
        : DEFAULT_PAGE_SIZE;

    // API 응답 상태. loading은 초기 로드만 true (이후 재요청 시 기존 데이터 유지).
    const [postPage, setPostPage] = useState<PostListPage | null>(null);
    const [error, setError] = useState<string | null>(null);
    const [loading, setLoading] = useState(true);

    // 검색 폼 입력값 (제출 전 편집용 로컬 상태).
    const [keywordInput, setKeywordInput] = useState(q);
    const [authorInput, setAuthorInput] = useState(author);

    // URL이 변경되면 폼 입력값을 동기화.
    // effect 대신 React 권장 "adjusting state during render" 패턴을 사용한다.
    // 참고: https://react.dev/learn/you-might-not-need-an-effect#adjusting-state-when-a-prop-changes
    const [prevQ, setPrevQ] = useState(q);
    const [prevAuthor, setPrevAuthor] = useState(author);
    if (q !== prevQ) {
        setPrevQ(q);
        setKeywordInput(q);
    }
    if (author !== prevAuthor) {
        setPrevAuthor(author);
        setAuthorInput(author);
    }

    // 검색 조건 또는 페이지가 변경되면 목록을 로드.
    // setState는 비동기 콜백 내에서만 호출하여 set-state-in-effect 규칙을 준수한다.
    useEffect(() => {
        let active = true;
        api.listPosts({
            q: q || undefined,
            author: author || undefined,
            page,
            size,
        })
            .then((data) => {
                if (active) {
                    setPostPage(data);
                    setError(null);
                }
            })
            .catch((err) => {
                if (active) {
                    setError(
                        isApiError(err)
                            ? err.message
                            : "게시글 목록을 불러오지 못했습니다.",
                    );
                }
            })
            .finally(() => {
                if (active) {
                    setLoading(false);
                }
            });
        return () => {
            active = false;
        };
    }, [q, author, page, size]);

    /**
     * 검색 폼 제출 처리.
     * 키워드와 작성자를 URL 쿼리 파라미터로 푸시하고 페이지를 1로 리셋한다.
     * 빈 값은 쿼리에서 제외한다.
     */
    function handleSearchSubmit(event: React.FormEvent<HTMLFormElement>) {
        event.preventDefault();
        const qs = new URLSearchParams();
        if (keywordInput.trim()) qs.set("q", keywordInput.trim());
        if (authorInput.trim()) qs.set("author", authorInput.trim());
        qs.set("page", String(DEFAULT_PAGE));
        router.replace(`/posts?${qs.toString()}`);
    }

    if (loading) {
        return <p>로딩 중...</p>;
    }

    const posts = postPage?.items ?? [];
    const totalPages = postPage?.totalPages ?? 0;
    const hasSearchCondition = Boolean(q || author);

    return (
        <div>
            <h1 className="page-title">게시글 목록</h1>

            {/* 검색 폼 */}
            <form className="search-form" onSubmit={handleSearchSubmit}>
                <div className="form-field search-form-field">
                    <label htmlFor="search-q">키워드</label>
                    <input
                        id="search-q"
                        className="form-input"
                        type="text"
                        value={keywordInput}
                        onChange={(e) => setKeywordInput(e.target.value)}
                        placeholder="제목 또는 본문 검색"
                        autoComplete="off"
                    />
                </div>
                <div className="form-field search-form-field">
                    <label htmlFor="search-author">작성자</label>
                    <input
                        id="search-author"
                        className="form-input"
                        type="text"
                        value={authorInput}
                        onChange={(e) => setAuthorInput(e.target.value)}
                        placeholder="작성자 이름 검색"
                        autoComplete="off"
                    />
                </div>
                <div className="form-actions search-form-actions">
                    <button type="submit" className="btn btn-primary">
                        검색
                    </button>
                </div>
            </form>

            {isAuthenticated(user) && (
                <div className="form-actions" style={{ marginBottom: 16 }}>
                    <Link href="/posts/new" className="btn btn-primary">
                        새 게시글 작성
                    </Link>
                </div>
            )}

            {error ? (
                <p className="error-message">{error}</p>
            ) : posts.length === 0 ? (
                <p className="empty-message">
                    {hasSearchCondition
                        ? "검색 결과가 없습니다."
                        : "게시글이 없습니다."}
                </p>
            ) : (
                <ul className="post-list">
                    {posts.map((post) => (
                        <li key={post.postKey} className="post-item">
                            <Link
                                href={`/posts/${post.postKey}`}
                                className="post-item-title"
                            >
                                {post.title}
                            </Link>
                            <p className="post-item-meta">
                                작성자: {post.authorDisplayName} ·{" "}
                                {formatDate(post.createdAt)}
                            </p>
                        </li>
                    ))}
                </ul>
            )}

            {/* 페이지네이션: totalPages > 1일 때만 표시. 검색 조건 유지. */}
            {totalPages > 1 && (
                <nav className="pagination" aria-label="페이지네이션">
                    {page > 1 && (
                        <Link
                            href={buildPaginationHref(
                                page - 1,
                                q,
                                author,
                                size,
                            )}
                            className="pagination-link"
                        >
                            이전
                        </Link>
                    )}
                    {Array.from(
                        { length: totalPages },
                        (_, i) => i + 1,
                    ).map((p) => (
                        <Link
                            key={p}
                            href={buildPaginationHref(p, q, author, size)}
                            className={`pagination-link${p === page ? " pagination-link-active" : ""}`}
                            aria-current={p === page ? "page" : undefined}
                        >
                            {p}
                        </Link>
                    ))}
                    {page < totalPages && (
                        <Link
                            href={buildPaginationHref(
                                page + 1,
                                q,
                                author,
                                size,
                            )}
                            className="pagination-link"
                        >
                            다음
                        </Link>
                    )}
                </nav>
            )}
        </div>
    );
}

/**
 * 페이지네이션 링크의 href를 생성한다.
 * 검색 조건(q, author)과 페이지 크기를 유지한다.
 */
function buildPaginationHref(
    targetPage: number,
    q: string,
    author: string,
    size: number,
): string {
    const qs = new URLSearchParams();
    if (q) qs.set("q", q);
    if (author) qs.set("author", author);
    if (size !== DEFAULT_PAGE_SIZE) qs.set("size", String(size));
    qs.set("page", String(targetPage));
    return `/posts?${qs.toString()}`;
}

/**
 * ISO 날짜 문자열을 간단한 형태로 포맷한다.
 */
function formatDate(iso: string): string {
    const date = new Date(iso);
    if (Number.isNaN(date.getTime())) {
        return iso;
    }
    return date.toLocaleDateString("ko-KR", {
        year: "numeric",
        month: "2-digit",
        day: "2-digit",
    });
}

"use client";

import { useEffect, useState } from "react";
import Link from "next/link";

import { api, isApiError } from "@/lib/api";
import { useAuth } from "@/features/auth/auth-context";
import { isAuthenticated } from "@/features/auth/permissions";
import type { PostListResponse } from "@/types";

/**
 * UI-1 게시글 목록 화면.
 * api.listPosts()로 전체 목록을 불러와 최신 순으로 렌더링한다.
 */
export default function PostsPage() {
    const { user } = useAuth();
    const [posts, setPosts] = useState<PostListResponse[]>([]);
    const [error, setError] = useState<string | null>(null);
    const [loading, setLoading] = useState(true);

    useEffect(() => {
        let active = true;
        api.listPosts()
            .then((data) => {
                if (active) {
                    setPosts(data);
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
    }, []);

    if (loading) {
        return <p>로딩 중...</p>;
    }

    return (
        <div>
            <h1 className="page-title">게시글 목록</h1>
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
                <p className="empty-message">게시글이 없습니다.</p>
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
        </div>
    );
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

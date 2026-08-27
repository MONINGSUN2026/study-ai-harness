"use client";

import { use } from "react";
import { useEffect, useState } from "react";
import Link from "next/link";
import { useRouter } from "next/navigation";

import { api, isApiError } from "@/lib/api";
import { useAuth } from "@/features/auth/auth-context";
import { isAdmin, isAuthor } from "@/features/auth/permissions";
import type { PostDetailResponse } from "@/types";

/**
 * UI-2 게시글 상세 화면.
 * api.getPost(postKey) 로 본문을 로드한다.
 * 작성자에게는 수정 버튼, 관리자에게는 삭제 버튼을 표시한다.
 */
export default function PostDetailPage({
    params,
}: {
    params: Promise<{ postId: string }>;
}) {
    const { postId } = use(params);
    const postKey = Number(postId);
    const isValidKey = Number.isFinite(postKey);

    const { user } = useAuth();
    const router = useRouter();

    const [post, setPost] = useState<PostDetailResponse | null>(null);
    const [error, setError] = useState<string | null>(null);
    const [loading, setLoading] = useState(true);
    const [deleting, setDeleting] = useState(false);

    useEffect(() => {
        if (!isValidKey) {
            return;
        }
        let active = true;
        api.getPost(postKey)
            .then((data) => {
                if (active) {
                    setPost(data);
                }
            })
            .catch((err) => {
                if (active) {
                    setError(
                        isApiError(err)
                            ? err.message
                            : "게시글을 불러오지 못했습니다.",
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
    }, [postKey, isValidKey]);

    async function handleDelete() {
        if (!post) {
            return;
        }
        const confirmed = window.confirm("정말로 이 게시글을 삭제하시겠습니까?");
        if (!confirmed) {
            return;
        }
        setDeleting(true);
        try {
            await api.deletePost(post.postKey);
            router.push("/posts");
        } catch (err) {
            setError(
                isApiError(err) ? err.message : "삭제에 실패했습니다.",
            );
            setDeleting(false);
        }
    }

    if (!isValidKey) {
        return (
            <div>
                <p className="error-message">잘못된 게시글 식별자입니다.</p>
                <div className="form-actions" style={{ marginTop: 16 }}>
                    <Link href="/posts" className="btn">
                        목록으로
                    </Link>
                </div>
            </div>
        );
    }

    if (loading) {
        return <p>로딩 중...</p>;
    }

    if (error) {
        return (
            <div>
                <p className="error-message">{error}</p>
                <div className="form-actions" style={{ marginTop: 16 }}>
                    <Link href="/posts" className="btn">
                        목록으로
                    </Link>
                </div>
            </div>
        );
    }

    if (!post) {
        return (
            <div>
                <p className="empty-message">게시글을 찾을 수 없습니다.</p>
                <Link href="/posts" className="btn">
                    목록으로
                </Link>
            </div>
        );
    }

    const canEdit = isAuthor(post, user);
    const canDelete = isAdmin(user);

    return (
        <div>
            <div className="post-detail-header">
                <h1 className="post-detail-title">{post.title}</h1>
                <p className="post-detail-meta">
                    작성자: {post.authorDisplayName} · 작성일:{" "}
                    {formatDate(post.createdAt)}
                    {post.updatedAt !== post.createdAt &&
                        ` · 수정일: ${formatDate(post.updatedAt)}`}
                </p>
            </div>
            <div className="post-detail-content">{post.content}</div>
            <div className="post-detail-actions">
                <Link href="/posts" className="btn">
                    목록으로
                </Link>
                {canEdit && (
                    <Link
                        href={`/posts/${post.postKey}/edit`}
                        className="btn btn-primary"
                    >
                        수정
                    </Link>
                )}
                {canDelete && (
                    <button
                        type="button"
                        onClick={handleDelete}
                        disabled={deleting}
                        className="btn btn-danger"
                    >
                        {deleting ? "삭제 중..." : "삭제"}
                    </button>
                )}
            </div>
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
    return date.toLocaleString("ko-KR", {
        year: "numeric",
        month: "2-digit",
        day: "2-digit",
        hour: "2-digit",
        minute: "2-digit",
    });
}

"use client";

import { use } from "react";
import { useEffect, useState } from "react";
import Link from "next/link";
import { useRouter } from "next/navigation";

import { api, isApiError } from "@/lib/api";
import { useAuth } from "@/features/auth/auth-context";
import { RequireAuth } from "@/features/auth/require-auth";
import { isAuthor } from "@/features/auth/permissions";
import { validateContent, validateTitle } from "@/lib/validation";
import type { PostDetailResponse } from "@/types";

/**
 * UI-4 게시글 수정 화면.
 * 작성자 본인만 접근 가능(RequireAuth 인증 + isAuthor 권한 확인).
 * 기존 내용을 불러와 수정 흐름을 단순화한다.
 */
export default function EditPostPage({
    params,
}: {
    params: Promise<{ postId: string }>;
}) {
    const { postId } = use(params);
    return (
        <RequireAuth>
            <EditPostForm postId={postId} />
        </RequireAuth>
    );
}

function EditPostForm({ postId }: { postId: string }) {
    const router = useRouter();
    const { user } = useAuth();

    const [post, setPost] = useState<PostDetailResponse | null>(null);
    const [title, setTitle] = useState("");
    const [content, setContent] = useState("");
    const [fieldErrors, setFieldErrors] = useState<{
        title?: string;
        content?: string;
    }>({});
    const [loadError, setLoadError] = useState<string | null>(null);
    const [submitError, setSubmitError] = useState<string | null>(null);
    const [loading, setLoading] = useState(true);
    const [submitting, setSubmitting] = useState(false);

    const postKey = Number(postId);
    const isValidKey = Number.isFinite(postKey);

    useEffect(() => {
        if (!isValidKey) {
            return;
        }
        let active = true;
        api.getPost(postKey)
            .then((data) => {
                if (active) {
                    setPost(data);
                    setTitle(data.title);
                    setContent(data.content);
                }
            })
            .catch((err) => {
                if (active) {
                    setLoadError(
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

    async function handleSubmit(event: React.FormEvent<HTMLFormElement>) {
        event.preventDefault();
        if (!post) {
            return;
        }

        const titleError = validateTitle(title);
        const contentError = validateContent(content);
        if (titleError || contentError) {
            setFieldErrors({
                title: titleError ?? undefined,
                content: contentError ?? undefined,
            });
            return;
        }
        setFieldErrors({});
        setSubmitError(null);
        setSubmitting(true);

        try {
            const updated = await api.updatePost(post.postKey, {
                title,
                content,
            });
            router.push(`/posts/${updated.postKey}`);
        } catch (err) {
            setSubmitError(
                isApiError(err) ? err.message : "수정에 실패했습니다.",
            );
            setSubmitting(false);
        }
    }

    if (!isValidKey) {
        return (
            <div>
                <p className="error-message">잘못된 게시글 식별자입니다.</p>
                <div className="form-actions" style={{ marginTop: 16 }}>
                    <button
                        type="button"
                        onClick={() => router.back()}
                        className="btn"
                    >
                        뒤로
                    </button>
                </div>
            </div>
        );
    }

    if (loading) {
        return <p>로딩 중...</p>;
    }

    if (loadError) {
        return (
            <div>
                <p className="error-message">{loadError}</p>
                <div className="form-actions" style={{ marginTop: 16 }}>
                    <button
                        type="button"
                        onClick={() => router.back()}
                        className="btn"
                    >
                        뒤로
                    </button>
                </div>
            </div>
        );
    }

    if (!post) {
        return <p className="empty-message">게시글을 찾을 수 없습니다.</p>;
    }

    if (!isAuthor(post, user)) {
        return (
            <div>
                <p className="error-message">수정 권한이 없습니다.</p>
                <div className="form-actions" style={{ marginTop: 16 }}>
                    <Link href={`/posts/${post.postKey}`} className="btn">
                        상세로
                    </Link>
                </div>
            </div>
        );
    }

    return (
        <form onSubmit={handleSubmit} className="form">
            <h1 className="page-title">게시글 수정</h1>
            {submitError && <p className="error-message">{submitError}</p>}
            <div className="form-field">
                <label htmlFor="title">제목</label>
                <input
                    id="title"
                    type="text"
                    value={title}
                    onChange={(e) => setTitle(e.target.value)}
                    maxLength={200}
                    className="form-input"
                    autoComplete="off"
                />
                {fieldErrors.title && (
                    <p className="error-message">{fieldErrors.title}</p>
                )}
            </div>
            <div className="form-field">
                <label htmlFor="content">본문</label>
                <textarea
                    id="content"
                    value={content}
                    onChange={(e) => setContent(e.target.value)}
                    className="form-input form-textarea"
                    rows={10}
                />
                {fieldErrors.content && (
                    <p className="error-message">{fieldErrors.content}</p>
                )}
            </div>
            <div className="form-actions">
                <button
                    type="submit"
                    disabled={submitting}
                    className="btn btn-primary"
                >
                    {submitting ? "수정 중..." : "수정"}
                </button>
                <button
                    type="button"
                    onClick={() => router.back()}
                    className="btn"
                >
                    취소
                </button>
            </div>
        </form>
    );
}

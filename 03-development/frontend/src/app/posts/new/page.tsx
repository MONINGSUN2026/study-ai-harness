"use client";

import { useState } from "react";
import { useRouter } from "next/navigation";

import { api, isApiError } from "@/lib/api";
import { RequireAuth } from "@/features/auth/require-auth";
import { validateContent, validateTitle } from "@/lib/validation";

/**
 * UI-3 게시글 작성 화면.
 * 로그인 필요(RequireAuth 가드).
 * 정확히 { title, content } 만 전송한다.
 */
export default function NewPostPage() {
    return (
        <RequireAuth>
            <NewPostForm />
        </RequireAuth>
    );
}

function NewPostForm() {
    const router = useRouter();
    const [title, setTitle] = useState("");
    const [content, setContent] = useState("");
    const [fieldErrors, setFieldErrors] = useState<{
        title?: string;
        content?: string;
    }>({});
    const [submitError, setSubmitError] = useState<string | null>(null);
    const [submitting, setSubmitting] = useState(false);

    async function handleSubmit(event: React.FormEvent<HTMLFormElement>) {
        event.preventDefault();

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
            const created = await api.createPost({ title, content });
            router.push(`/posts/${created.postKey}`);
        } catch (err) {
            setSubmitError(
                isApiError(err) ? err.message : "작성에 실패했습니다.",
            );
            setSubmitting(false);
        }
    }

    return (
        <form onSubmit={handleSubmit} className="form">
            <h1 className="page-title">새 게시글 작성</h1>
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
                    {submitting ? "작성 중..." : "작성"}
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

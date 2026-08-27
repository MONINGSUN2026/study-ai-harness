"use client";

import { useState } from "react";
import Link from "next/link";
import { useRouter, useSearchParams } from "next/navigation";

import { isApiError } from "@/lib/api";
import { useAuth } from "@/features/auth/auth-context";

/**
 * UI-6 로그인 화면.
 * 로그인 성공 후 from query 에 보존된 원래 경로로 복귀한다.
 * from 이 없으면 /posts 로 이동한다.
 */
export default function LoginPage() {
    const router = useRouter();
    const searchParams = useSearchParams();
    const { login } = useAuth();

    const [username, setUsername] = useState("");
    const [password, setPassword] = useState("");
    const [submitError, setSubmitError] = useState<string | null>(null);
    const [submitting, setSubmitting] = useState(false);

    async function handleSubmit(event: React.FormEvent<HTMLFormElement>) {
        event.preventDefault();
        setSubmitError(null);
        setSubmitting(true);

        try {
            await login({ username, password });
            const from = searchParams.get("from");
            // open redirect 방지: 상대 경로만 허용한다.
            const safeFrom =
                from && from.startsWith("/") && !from.startsWith("//")
                    ? from
                    : "/posts";
            router.replace(safeFrom);
        } catch (err) {
            setSubmitError(
                isApiError(err) ? err.message : "로그인에 실패했습니다.",
            );
            setSubmitting(false);
        }
    }

    return (
        <form onSubmit={handleSubmit} className="form">
            <h1 className="page-title">로그인</h1>
            {submitError && <p className="error-message">{submitError}</p>}
            <div className="form-field">
                <label htmlFor="username">아이디</label>
                <input
                    id="username"
                    type="text"
                    value={username}
                    onChange={(e) => setUsername(e.target.value)}
                    className="form-input"
                    autoComplete="username"
                />
            </div>
            <div className="form-field">
                <label htmlFor="password">비밀번호</label>
                <input
                    id="password"
                    type="password"
                    value={password}
                    onChange={(e) => setPassword(e.target.value)}
                    className="form-input"
                    autoComplete="current-password"
                />
            </div>
            <div className="form-actions">
                <button
                    type="submit"
                    disabled={submitting}
                    className="btn btn-primary"
                >
                    {submitting ? "로그인 중..." : "로그인"}
                </button>
                <Link href="/signup" className="btn">
                    회원가입
                </Link>
            </div>
        </form>
    );
}

"use client";

import { useState } from "react";
import Link from "next/link";
import { useRouter } from "next/navigation";

import { isApiError } from "@/lib/api";
import { useAuth } from "@/features/auth/auth-context";
import {
    validateDisplayName,
    validatePassword,
    validateUsername,
} from "@/lib/validation";

/**
 * UI-5 회원가입 화면.
 * 필수 입력(username, password, displayName)만 받는다.
 * 회원가입은 세션을 생성하지 않으므로 완료 후 로그인 페이지로 이동한다.
 */
export default function SignupPage() {
    const router = useRouter();
    const { signup } = useAuth();

    const [username, setUsername] = useState("");
    const [password, setPassword] = useState("");
    const [displayName, setDisplayName] = useState("");
    const [fieldErrors, setFieldErrors] = useState<{
        username?: string;
        password?: string;
        displayName?: string;
    }>({});
    const [submitError, setSubmitError] = useState<string | null>(null);
    const [submitting, setSubmitting] = useState(false);

    async function handleSubmit(event: React.FormEvent<HTMLFormElement>) {
        event.preventDefault();

        const usernameError = validateUsername(username);
        const passwordError = validatePassword(password);
        const displayNameError = validateDisplayName(displayName);
        if (usernameError || passwordError || displayNameError) {
            setFieldErrors({
                username: usernameError ?? undefined,
                password: passwordError ?? undefined,
                displayName: displayNameError ?? undefined,
            });
            return;
        }
        setFieldErrors({});
        setSubmitError(null);
        setSubmitting(true);

        try {
            await signup({ username, password, displayName });
            router.push("/login");
        } catch (err) {
            setSubmitError(
                isApiError(err) ? err.message : "회원가입에 실패했습니다.",
            );
            setSubmitting(false);
        }
    }

    return (
        <form onSubmit={handleSubmit} className="form">
            <h1 className="page-title">회원가입</h1>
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
                {fieldErrors.username && (
                    <p className="error-message">{fieldErrors.username}</p>
                )}
            </div>
            <div className="form-field">
                <label htmlFor="password">비밀번호</label>
                <input
                    id="password"
                    type="password"
                    value={password}
                    onChange={(e) => setPassword(e.target.value)}
                    className="form-input"
                    autoComplete="new-password"
                />
                {fieldErrors.password && (
                    <p className="error-message">{fieldErrors.password}</p>
                )}
            </div>
            <div className="form-field">
                <label htmlFor="displayName">표시 이름</label>
                <input
                    id="displayName"
                    type="text"
                    value={displayName}
                    onChange={(e) => setDisplayName(e.target.value)}
                    className="form-input"
                    autoComplete="nickname"
                />
                {fieldErrors.displayName && (
                    <p className="error-message">{fieldErrors.displayName}</p>
                )}
            </div>
            <div className="form-actions">
                <button
                    type="submit"
                    disabled={submitting}
                    className="btn btn-primary"
                >
                    {submitting ? "가입 중..." : "회원가입"}
                </button>
                <Link href="/login" className="btn">
                    로그인으로
                </Link>
            </div>
        </form>
    );
}

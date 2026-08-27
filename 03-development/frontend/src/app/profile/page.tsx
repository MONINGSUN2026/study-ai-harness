"use client";

import { useState } from "react";

import { isApiError } from "@/lib/api";
import { useAuth } from "@/features/auth/auth-context";
import { RequireAuth } from "@/features/auth/require-auth";
import {
    validateDisplayName,
    validatePassword,
} from "@/lib/validation";

/**
 * 프로필 수정 화면.
 * 로그인 필요(RequireAuth 가드).
 * displayName 과 newPassword 중 최소 하나는 입력해야 한다.
 */
export default function ProfilePage() {
    return (
        <RequireAuth>
            <ProfileForm />
        </RequireAuth>
    );
}

function ProfileForm() {
    const { user, updateProfile } = useAuth();

    const [displayName, setDisplayName] = useState(user?.displayName ?? "");
    const [newPassword, setNewPassword] = useState("");
    const [fieldErrors, setFieldErrors] = useState<{
        displayName?: string;
        newPassword?: string;
    }>({});
    const [submitError, setSubmitError] = useState<string | null>(null);
    const [successMessage, setSuccessMessage] = useState<string | null>(null);
    const [submitting, setSubmitting] = useState(false);

    async function handleSubmit(event: React.FormEvent<HTMLFormElement>) {
        event.preventDefault();

        const displayNameError = displayName
            ? validateDisplayName(displayName)
            : null;
        const passwordError = newPassword ? validatePassword(newPassword) : null;

        if (displayNameError || passwordError) {
            setFieldErrors({
                displayName: displayNameError ?? undefined,
                newPassword: passwordError ?? undefined,
            });
            return;
        }
        setFieldErrors({});
        setSubmitError(null);
        setSuccessMessage(null);
        setSubmitting(true);

        const body: {
            displayName?: string;
            newPassword?: string;
        } = {};
        if (displayName) {
            body.displayName = displayName;
        }
        if (newPassword) {
            body.newPassword = newPassword;
        }

        if (!body.displayName && !body.newPassword) {
            setSubmitError("변경할 항목을 하나 이상 입력해주세요.");
            setSubmitting(false);
            return;
        }

        try {
            await updateProfile(body);
            setSuccessMessage("프로필이 수정되었습니다.");
            setNewPassword("");
        } catch (err) {
            setSubmitError(
                isApiError(err) ? err.message : "프로필 수정에 실패했습니다.",
            );
        } finally {
            setSubmitting(false);
        }
    }

    return (
        <form onSubmit={handleSubmit} className="form">
            <h1 className="page-title">내 정보</h1>
            <p className="info-message">
                아이디: {user?.username} · 권한: {user?.role}
            </p>
            {successMessage && (
                <p className="info-message">{successMessage}</p>
            )}
            {submitError && <p className="error-message">{submitError}</p>}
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
            <div className="form-field">
                <label htmlFor="newPassword">
                    새 비밀번호 (변경 시에만 입력)
                </label>
                <input
                    id="newPassword"
                    type="password"
                    value={newPassword}
                    onChange={(e) => setNewPassword(e.target.value)}
                    className="form-input"
                    autoComplete="new-password"
                />
                {fieldErrors.newPassword && (
                    <p className="error-message">{fieldErrors.newPassword}</p>
                )}
            </div>
            <div className="form-actions">
                <button
                    type="submit"
                    disabled={submitting}
                    className="btn btn-primary"
                >
                    {submitting ? "수정 중..." : "프로필 수정"}
                </button>
            </div>
        </form>
    );
}

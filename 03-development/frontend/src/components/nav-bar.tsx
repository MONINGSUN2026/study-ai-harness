"use client";

import Link from "next/link";

import { useAuth } from "@/features/auth/auth-context";

/**
 * 전역 네비게이션 바.
 * 인증 상태에 따라 로그인/회원가입 또는 내 정보/로그아웃 링크를 표시한다.
 */
export function NavBar() {
    const { user, logout, isLoading } = useAuth();

    return (
        <nav className="nav-bar">
            <Link href="/posts" className="nav-link nav-brand">
                게시판
            </Link>
            {isLoading ? null : user ? (
                <div className="nav-actions">
                    <span className="nav-user">{user.displayName}님</span>
                    <Link href="/profile" className="nav-link">
                        내 정보
                    </Link>
                    <button
                        type="button"
                        onClick={() => {
                            void logout();
                        }}
                        className="nav-link nav-button"
                    >
                        로그아웃
                    </button>
                </div>
            ) : (
                <div className="nav-actions">
                    <Link href="/login" className="nav-link">
                        로그인
                    </Link>
                    <Link href="/signup" className="nav-link">
                        회원가입
                    </Link>
                </div>
            )}
        </nav>
    );
}

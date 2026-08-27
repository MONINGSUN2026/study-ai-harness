"use client";

import type { ReactNode } from "react";
import { useEffect } from "react";
import { usePathname, useRouter } from "next/navigation";

import { useAuth } from "./auth-context";

/**
 * 인증이 필요한 페이지를 감싸는 라우팅 가드.
 * 미인증 시 현재 경로를 from query 에 보존하여 /login 으로 리다이렉트한다.
 * 로그인 완료 후 원래 경로로 복귀할 수 있도록 한다.
 */
export function RequireAuth({ children }: { children: ReactNode }) {
    const { user, isLoading } = useAuth();
    const router = useRouter();
    const pathname = usePathname();

    useEffect(() => {
        if (isLoading) {
            return;
        }
        if (!user) {
            const from = encodeURIComponent(pathname);
            router.replace(`/login?from=${from}`);
        }
    }, [user, isLoading, pathname, router]);

    if (isLoading) {
        return <p>로딩 중...</p>;
    }

    if (!user) {
        return null;
    }

    return <>{children}</>;
}

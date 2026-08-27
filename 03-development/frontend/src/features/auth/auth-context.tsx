"use client";

import { createContext, useCallback, useContext, useEffect, useState } from "react";
import type { ReactNode } from "react";

import { api } from "@/lib/api";
import type {
    AuthUserResponse,
    LoginRequest,
    ProfileUpdateRequest,
    SignupRequest,
} from "@/types";

/**
 * 인증 컨텍스트 값.
 * user 가 null 이면 비로그인 상태다.
 * isLoading 은 앱 진입 시 api.me() 호출이 진행 중인지 나타낸다.
 */
interface AuthContextValue {
    user: AuthUserResponse | null;
    isLoading: boolean;
    login: (body: LoginRequest) => Promise<AuthUserResponse>;
    logout: () => Promise<void>;
    signup: (body: SignupRequest) => Promise<AuthUserResponse>;
    updateProfile: (body: ProfileUpdateRequest) => Promise<AuthUserResponse>;
}

const AuthContext = createContext<AuthContextValue | null>(null);

/**
 * 인증 상태를 앱 전역에 제공하는 Provider.
 * 마운트 시 api.me() 로 현재 세션의 사용자를 로드한다.
 * 401 등 실패 시 user 를 null 로 설정하여 비로그인 상태로 둔다.
 */
export function AuthProvider({ children }: { children: ReactNode }) {
    const [user, setUser] = useState<AuthUserResponse | null>(null);
    const [isLoading, setIsLoading] = useState(true);

    useEffect(() => {
        let active = true;
        api.me()
            .then((response) => {
                if (active) {
                    setUser(response);
                }
            })
            .catch(() => {
                // 미인증(401) 또는 네트워크 오류 시 비로그인 상태로 간주한다.
                if (active) {
                    setUser(null);
                }
            })
            .finally(() => {
                if (active) {
                    setIsLoading(false);
                }
            });
        return () => {
            active = false;
        };
    }, []);

    const login = useCallback(async (body: LoginRequest) => {
        const response = await api.login(body);
        setUser(response);
        return response;
    }, []);

    const logout = useCallback(async () => {
        try {
            await api.logout();
        } finally {
            // API 호출 실패와 무관하게 클라이언트 인증 상태는 해제한다.
            setUser(null);
        }
    }, []);

    const signup = useCallback(async (body: SignupRequest) => {
        // 회원가입은 세션을 생성하지 않으므로 user 상태를 변경하지 않는다.
        return api.signup(body);
    }, []);

    const updateProfile = useCallback(async (body: ProfileUpdateRequest) => {
        const response = await api.updateProfile(body);
        setUser(response);
        return response;
    }, []);

    const value: AuthContextValue = {
        user,
        isLoading,
        login,
        logout,
        signup,
        updateProfile,
    };

    return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

/**
 * 인증 컨텍스트에 접근하는 훅.
 * AuthProvider 내부에서만 호출할 수 있다.
 */
export function useAuth(): AuthContextValue {
    const context = useContext(AuthContext);
    if (context === null) {
        throw new Error("useAuth 는 AuthProvider 내부에서만 사용할 수 있습니다.");
    }
    return context;
}

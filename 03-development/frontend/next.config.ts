import type { NextConfig } from "next";

// 백엔드 API 베이스 URL. 로컬 개발에서는 포트 8011의 Spring Boot 서버.
// next.config rewrites는 Next 서버에서 동작하므로 서버 전용 환경변수를 사용한다.
const backendUrl = process.env.BACKEND_URL ?? "http://localhost:8011";

const nextConfig: NextConfig = {
    // /api/* 요청을 백엔드로 프록시하여 same-origin 처럼 동작시킨다.
    // CORS 비활성화 백엔드를 same-origin 우회로 처리하고,
    // 세션 쿠키(JSESSIONID)도 같은 출처로 전송된다.
    async rewrites() {
        return [
            {
                source: "/api/:path*",
                destination: `${backendUrl}/api/:path*`,
            },
        ];
    },
};

export default nextConfig;

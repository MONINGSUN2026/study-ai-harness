# Frontend

게시판 MVP 프론트엔드. Next.js 16(App Router) + React 19 + TypeScript 기반.

## 개요

- **프레임워크**: Next.js 16.3.3 (App Router)
- **UI 라이브러리**: React 19.2.8
- **언어**: TypeScript 5
- **인증**: 세션 기반(JSESSIONID 쿠키), `credentials: "include"` 필수

## 개발 실행

```bash
npm install
npm run dev
```

- 개발 서버 포트: **8012** (`http://localhost:8012`)
- 백엔드는 `localhost:8011`에서 실행 중이어야 한다(프록시 rewrites 의존).

## 스크립트

| 스크립트 | 명령 | 설명 |
| --- | --- | --- |
| `dev` | `next dev --port 8012` | 개발 서버 시작(포트 8012) |
| `build` | `next build` | 프로덕션 빌드 |
| `start` | `next start` | 빌드 결과 실행 |
| `lint` | `eslint` | 린트 검사 |
| `typecheck` | `tsc --noEmit` | 타입 검사 |

## 환경변수

| 변수 | 범위 | 기본값 | 설명 |
| --- | --- | --- | --- |
| `BACKEND_URL` | 서버 전용 | `http://localhost:8011` | `next.config.ts` rewrites destination. 브라우저에 노출되지 않는다. |
| `NEXT_PUBLIC_API_BASE_URL` | 클라이언트/서버 | `""`(빈 문자열) | API 클라이언트(`src/lib/api.ts`)의 fetch base URL. 기본값은 상대경로 `/api/...`를 사용하며, 서버 컴포넌트에서 fetch 시 절대 URL이 필요하다. |

비밀값은 repository에 기록하지 않는다.

## API 프록시(CORS 우회)

`next.config.ts`의 `rewrites`가 `/api/:path*` 요청을 `${BACKEND_URL}/api/:path*`로 프록시한다.

- 백엔드 CORS가 비활성화되어 있어, same-origin 요청으로 우회한다.
- 세션 쿠키(JSESSIONID)도 같은 출처로 전송된다.
- 프론트엔드 코드는 항상 상대경로 `/api/...`만 사용한다.

## 인증

- 세션 기반 인증. 모든 API 호출은 `credentials: "include"`를 포함한다.
- `AuthProvider`(`src/features/auth/auth-context.tsx`)가 마운트 시 `GET /api/auth/me`로 현재 사용자를 로드한다.
- `useAuth` 훅으로 `user`, `isLoading`, `login`, `logout`, `signup`, `updateProfile`에 접근한다.
- `role` 값은 백엔드 `AuthUserResponse.role`의 원시값인 `"USER"` 또는 `"ADMIN"`을 그대로 사용한다(Spring Security의 `ROLE_` prefix는 백엔드 권한 부여 시에만 사용).

## 화면 라우트

| 경로 | 화면 | 접근 권한 |
| --- | --- | --- |
| `/posts` | 게시글 목록 | 비로그인 허용 |
| `/posts/{postId}` | 게시글 상세 | 비로그인 허용 |
| `/posts/new` | 게시글 작성 | 로그인 필요 |
| `/posts/{postId}/edit` | 게시글 수정 | 작성자 본인 |
| `/signup` | 회원가입 | - |
| `/login` | 로그인 | - |
| `/profile` | 프로필 | 로그인 필요 |

게시글 삭제는 관리자(`ADMIN`) 권한만 가능하다.

## 디렉토리 구조

```text
src/
  app/         Next.js App Router 페이지 및 레이아웃
  components/  공통 UI 컴포넌트
  features/    도메인 기능 단위(현재 auth/)
  lib/         API 클라이언트, 유틸리티
  types/        공용 타입 정의
```

## 참고 문서

- 백엔드 API 명세: [../../02-design/api/DSN-SPEC-001-v0.3.md](../../02-design/api/DSN-SPEC-001-v0.3.md)
- 코드 컨벤션: [../CODE-CONVENTIONS.md](../CODE-CONVENTIONS.md)

## 주의

`frontend/AGENTS.md` 및 `frontend/CLAUDE.md`는 Next.js 16이 `next dev` 실행 시 자동으로 관리하는 파일이다. 수동으로 편집하지 않는다.

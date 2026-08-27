# API 설계 명세

## 메타
- **상태**: Decided
- **버전**: v0.4
- **작성일**: 2026-08-27
- **책임자**: MONINGSUN
- **결정권자**: MONINGSUN

## 관련 문서
- `../../01-planning/requirements/PLN-SPEC-001-v0.5.md`
- `../architecture/DSN-SPEC-001-v0.3.md`
- `../../00-governance/reviews/GOV-REPORT-008-v0.1.md`
- `DSN-SPEC-001-v0.3.md`

## 1. 공통 기준
- 요청과 응답은 JSON을 기본으로 한다.
- 인증은 세션 기반으로 처리한다.
- 관리자 삭제 권한은 API 권한 검사에서 별도로 구분한다.
- 오류 응답은 `code`, `message`, `details`, `timestamp` 구조를 따른다.

## 2. API 목록
| ID | Method | Path | 권한 | 목적 | 관련 요구사항 |
| --- | --- | --- | --- | --- | --- |
| API-1 | GET | `/api/posts` | 공개 | 게시글 검색·페이징 목록 조회 | FR-PRD-1, FR-PRD-12, FR-PRD-13 |
| API-2 | GET | `/api/posts/{postId}` | 공개 | 게시글 상세 조회 | FR-PRD-2 |
| API-3 | POST | `/api/posts` | 로그인 사용자 | 게시글 작성 | FR-PRD-5, FR-PRD-8 |
| API-4 | PUT | `/api/posts/{postId}` | 작성자 | 게시글 수정 | FR-PRD-6, FR-PRD-9 |
| API-5 | DELETE | `/api/posts/{postId}` | 관리자 | 게시글 삭제 | FR-PRD-7 |
| API-6 | POST | `/api/auth/signup` | 공개 | 회원가입 | FR-PRD-3 |
| API-7 | POST | `/api/auth/login` | 공개 | 로그인 및 세션 생성 | FR-PRD-4 |
| API-8 | POST | `/api/auth/logout` | 로그인 사용자 | 로그아웃 및 세션 종료 | FR-PRD-4 |
| API-9 | GET | `/api/auth/me` | 로그인 사용자 | 현재 사용자 확인 | FR-PRD-4 |
| API-10 | PATCH | `/api/auth/me` | 로그인 사용자 | 프로필(표시명) 수정 | FR-PRD-11 |

## 3. API 상세

### API-1. 게시글 검색·페이징 목록 조회
- **Method**: `GET`
- **Path**: `/api/posts`
- **권한**: 공개
- **관련 요구사항**: FR-PRD-1, FR-PRD-12, FR-PRD-13

#### 쿼리 파라미터
| 이름 | 필수 | 타입 | 기본값 | 제약 | 설명 |
| --- | --- | --- | --- | --- | --- |
| `q` | optional | string | - | - | 제목·본문 대상 OR 통합 검색 (대소문자 무시 LIKE) |
| `author` | optional | string | - | - | 작성자 username·displayName 대상 OR 검색 |
| `page` | optional | int | 1 | 최소 1 | 페이지 번호 (1-base) |
| `size` | optional | int | 10 | 1 ~ 100 | 페이지당 항목 수 |

#### 응답
- **상태**: `200 OK`
- **본문**: `PostListPage`

| 필드 | 타입 | 설명 |
| --- | --- | --- |
| `items` | `PostListResponse[]` | 게시글 목록 |
| `totalCount` | `long` | 전체 일치 항목 수 |
| `page` | `int` | 현재 페이지 |
| `size` | `int` | 페이지당 항목 수 |
| `totalPages` | `int` | 전체 페이지 수 |

```json
{
    "items": [],
    "totalCount": 0,
    "page": 1,
    "size": 10,
    "totalPages": 0
}
```

#### 오류
| HTTP 상태 | `code` | 조건 |
| --- | --- | --- |
| 422 | `REQ-4220` | `page`/`size` 검증 실패 (`page < 1` 또는 `size`가 1~100 범위 초과) |

## 4. 결정 근거
- **결정 근거**: 본 문서는 이슈 #1(게시글 검색·필터·페이지네이션) 결정에 따라 `GET /api/posts`에 검색(`q`/`author`)과 페이징(`page`/`size`) 및 `PostListPage` 응답 구조를 반영하여 `DSN-SPEC-001-v0.3.md`를 대체한다.

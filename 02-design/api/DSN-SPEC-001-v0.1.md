# API 설계 명세

## 메타
- **상태**: Superseded
- **버전**: v0.1
- **작성일**: 2026-07-20
- **책임자**: MONINGSUN
- **결정권자**: MONINGSUN

## 관련 문서
- `../../01-planning/requirements/PLN-SPEC-001-v0.1.md`
- `../architecture/DSN-SPEC-001-v0.1.md`

## 1. 목적
게시판 MVP의 화면과 백엔드 사이에 필요한 REST API 범위와 권한 기준을 정의한다.

## 2. 공통 기준
- 요청과 응답은 JSON을 기본으로 한다.
- 인증이 필요한 API는 Spring Security 보호 대상으로 둔다.
- 권한 실패는 인증 여부와 작성자 여부를 구분해 처리한다.
- 상세 오류 형식은 개발 단계에서 구현 기술에 맞춰 구체화하되, 테스트 단계에서 상태 코드와 메시지를 검증 가능해야 한다.

## 3. API 목록
| ID | Method | Path | 권한 | 목적 | 관련 요구사항 |
| --- | --- | --- | --- | --- | --- |
| API-1 | GET | `/api/posts` | 공개 | 게시글 목록 조회 | FR-PRD-1 |
| API-2 | GET | `/api/posts/{postId}` | 공개 | 게시글 상세 조회 | FR-PRD-2 |
| API-3 | POST | `/api/posts` | 인증 사용자 | 게시글 작성 | FR-PRD-5, FR-PRD-8 |
| API-4 | PUT | `/api/posts/{postId}` | 작성자 | 게시글 수정 | FR-PRD-6, FR-PRD-9 |
| API-5 | DELETE | `/api/posts/{postId}` | 작성자 | 게시글 삭제 | FR-PRD-7, FR-PRD-9 |
| API-6 | POST | `/api/auth/signup` | 공개 | 회원가입 | FR-PRD-3 |
| API-7 | POST | `/api/auth/login` | 공개 | 로그인 | FR-PRD-4 |
| API-8 | POST | `/api/auth/logout` | 인증 사용자 | 로그아웃 | FR-PRD-4 |
| API-9 | GET | `/api/auth/me` | 인증 사용자 | 현재 사용자 확인 | FR-PRD-4 |

## 4. 주요 데이터 항목
| 리소스 | 필드 | 설명 |
| --- | --- | --- |
| Post | `id`, `title`, `content`, `authorId`, `authorName`, `createdAt`, `updatedAt` | 게시글 조회와 작성자 권한 판단에 사용 |
| User | `id`, `username`, `displayName` | 로그인 사용자 식별과 작성자 표시 기준 |
| AuthRequest | `username`, `password` | 회원가입과 로그인 입력 |

## 5. 권한 실패 기준
| 상황 | 처리 기준 |
| --- | --- |
| 비로그인 사용자가 작성/수정/삭제 요청 | 인증 필요 응답 |
| 작성자가 아닌 사용자가 수정/삭제 요청 | 권한 없음 응답 |
| 존재하지 않는 게시글 조회/수정/삭제 | 리소스 없음 응답 |

## 6. 결정 근거
- **결정 근거**: 본 문서는 Decided 상태로 제출되며, 설계 단계 API 산출물로 기록한다.

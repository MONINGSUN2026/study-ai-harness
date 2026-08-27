# 데이터 모델 설계

## 메타
- **상태**: Superseded
- **버전**: v0.2
- **작성일**: 2026-07-20
- **책임자**: MONINGSUN
- **결정권자**: MONINGSUN

## 관련 문서
- `../../01-planning/requirements/PLN-SPEC-001-v0.2.md`
- `../architecture/DSN-SPEC-001-v0.2.md`
- `DSN-SPEC-001-v0.1.md`

## 1. 목적
게시판 MVP의 사용자, 관리자 권한, 게시글, 작성자 수정 권한, 관리자 삭제 권한 판단에 필요한 최소 데이터 구조를 정의한다. DB는 PostgreSQL을 사용한다.

## 2. 엔티티
| 엔티티 | 목적 | 관련 요구사항 |
| --- | --- | --- |
| User | 회원가입, 로그인, 작성자 및 관리자 식별 | FR-PRD-3, FR-PRD-4, FR-PRD-7 |
| Post | 게시글 목록/상세/작성/수정/삭제 | FR-PRD-1 ~ FR-PRD-7 |

## 3. User
| 필드 | 설명 | 제약 |
| --- | --- | --- |
| `id` | 사용자 식별자 | Primary Key |
| `username` | 로그인 ID | Unique, Required |
| `passwordHash` | 비밀번호 해시 | Required |
| `displayName` | 화면 표시 이름 | Required |
| `role` | 사용자 권한 역할 | Required, 기본값 USER, 관리자 ADMIN |
| `createdAt` | 생성일시 | Required |
| `updatedAt` | 수정일시 | Required |

## 4. Post
| 필드 | 설명 | 제약 |
| --- | --- | --- |
| `id` | 게시글 식별자 | Primary Key |
| `title` | 제목 | Required |
| `content` | 본문 | Required |
| `authorId` | 작성자 사용자 식별자 | Foreign Key: User.id |
| `createdAt` | 생성일시 | Required |
| `updatedAt` | 수정일시 | Required |

## 5. 권한 기준
| 기능 | 판단 기준 |
| --- | --- |
| 게시글 수정 | `Post.authorId`와 현재 세션 사용자 `User.id`가 일치할 때 허용 |
| 게시글 삭제 | 현재 세션 사용자 `role`이 ADMIN일 때 허용 |

## 6. 개발 인계
SQL DDL/DCL은 개발 단계에서 작성한다.

## 7. 결정 근거
- **결정 근거**: 본 문서는 `GOV-REPORT-003-v1.0.md` 결정에 따라 `DSN-SPEC-001-v0.1.md`를 대체한다.
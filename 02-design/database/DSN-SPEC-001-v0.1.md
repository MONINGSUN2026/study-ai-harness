# 데이터 모델 설계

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
게시판 MVP의 사용자, 게시글, 작성자 권한 판단에 필요한 최소 데이터 구조를 정의한다.

## 2. 엔티티
| 엔티티 | 목적 | 관련 요구사항 |
| --- | --- | --- |
| User | 회원가입, 로그인, 작성자 식별 | FR-PRD-3, FR-PRD-4 |
| Post | 게시글 목록/상세/작성/수정/삭제 | FR-PRD-1 ~ FR-PRD-7 |

## 3. User
| 필드 | 설명 | 제약 |
| --- | --- | --- |
| `id` | 사용자 식별자 | Primary Key |
| `username` | 로그인 ID | Unique, Required |
| `passwordHash` | 비밀번호 해시 | Required |
| `displayName` | 화면 표시 이름 | Required |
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

## 5. 관계와 권한
| 관계 | 기준 |
| --- | --- |
| User 1:N Post | 한 사용자는 여러 게시글을 작성할 수 있다. |
| 작성자 권한 | `Post.authorId`와 현재 인증 사용자 `User.id`가 일치할 때 수정/삭제를 허용한다. |

## 6. 제외 데이터
댓글, 첨부파일, 검색 인덱스, 관리자 권한 테이블은 1차 MVP 범위에서 제외한다.

## 7. 결정 근거
- **결정 근거**: 본 문서는 Decided 상태로 제출되며, 설계 단계 데이터 모델 산출물로 기록한다.

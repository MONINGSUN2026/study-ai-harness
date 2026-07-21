# 데이터 모델 설계

## 메타
- **상태**: Superseded
- **버전**: v0.3
- **작성일**: 2026-07-21
- **책임자**: MONINGSUN
- **결정권자**: MONINGSUN

## 관련 문서
- `../../00-governance/reviews/GOV-REPORT-006-v0.1.md`
- `DSN-SPEC-001-v0.2.md`

## 1. 목적
PostgreSQL database `TEST_BOARD`에서 사용할 데이터 모델과 DB naming 규칙을 정의한다.

## 2. Database 기준
| 항목 | 기준 |
| --- | --- |
| DBMS | PostgreSQL |
| Database name | `TEST_BOARD` |
| DB 객체 naming | UPPER_SNAKE_CASE |
| Key column suffix | `KEY` |
| PK identity column | `<TABLE_NAME>_KEY` |
| FK column | 참조 대상 table 기준 `<TABLE_NAME>_KEY` |

## 3. 엔티티
| 엔티티 | DB table | 목적 |
| --- | --- | --- |
| User | `USER` 또는 승인된 대체 table name | 회원가입, 로그인, 작성자 및 관리자 식별 |
| Post | `POST` 또는 승인된 대체 table name | 게시글 조회, 작성, 수정, 삭제 |

## 4. User table 기준
| Column | 설명 | 제약 |
| --- | --- | --- |
| `USER_KEY` | 사용자 식별 key | Primary Key |
| `USERNAME` | 로그인 ID | Unique, Required |
| `PASSWORD_HASH` | 비밀번호 hash | Required |
| `DISPLAY_NAME` | 화면 표시 이름 | Required |
| `ROLE` | 사용자 권한 역할 | Required |
| `CREATED_AT` | 생성일시 | Required |
| `UPDATED_AT` | 수정일시 | Required |

## 5. Post table 기준
| Column | 설명 | 제약 |
| --- | --- | --- |
| `POST_KEY` | 게시글 식별 key | Primary Key |
| `TITLE` | 제목 | Required |
| `CONTENT` | 본문 | Required |
| `USER_KEY` | 작성자 사용자 key | Foreign Key |
| `CREATED_AT` | 생성일시 | Required |
| `UPDATED_AT` | 수정일시 | Required |

## 6. 변수명 기준
- DB 객체 이름은 UPPER_SNAKE_CASE를 사용한다.
- 이름은 의미가 즉시 드러나야 한다.
- 단순한 단어를 불필요하게 길게 늘여 쓰지 않는다.
- 축약어는 팀에서 의미가 명확한 경우에만 사용한다.
- 예: count 의미는 `COUNT`보다 `CNT`를 사용할 수 있다.

## 7. 결정 근거
- **결정 근거**: 본 문서는 GOV-REPORT-006 v0.1 결정에 따라 `DSN-SPEC-001-v0.2.md`를 대체한다.
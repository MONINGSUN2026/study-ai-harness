# 데이터 모델 설계

## 메타
- **상태**: Decided
- **버전**: v0.4
- **작성일**: 2026-07-21
- **책임자**: MONINGSUN
- **결정권자**: MONINGSUN

## 관련 문서
- `../../05-deployment/environments/DEP-SPEC-001-v0.4.md`
- `DSN-SPEC-001-v0.3.md`

## 1. 목적
PostgreSQL database `TEST_BOARD`에서 사용할 게시판 데이터 모델과 DB naming 규칙을 정의한다.

## 2. Database 기준
| 항목 | 기준 |
| --- | --- |
| DBMS | PostgreSQL |
| Database name | `TEST_BOARD` |
| Schema | `public` |
| DB 객체 naming | UPPER_SNAKE_CASE |
| Table prefix | table 이름에만 `TB_` 사용 |
| Column prefix | `TB_` prefix 미사용 |
| Key column suffix | `KEY` |
| PK identity column | `<엔티티>_KEY` |
| FK column | 참조 대상 엔티티 기준 `<엔티티>_KEY` |

## 3. Table 기준
| 엔티티 | DB table | 목적 |
| --- | --- | --- |
| User | `TB_USER` | 회원가입, 로그인, 작성자 및 관리자 식별 |
| Post | `TB_POST` | 게시글 조회, 작성, 수정, 삭제 |

## 4. `TB_USER` table 기준
| Column | Type | 제약 |
| --- | --- | --- |
| `USER_KEY` | `BIGINT GENERATED ALWAYS AS IDENTITY` | Primary Key |
| `USERNAME` | `VARCHAR(100)` | Unique, Required |
| `PASSWORD_HASH` | `VARCHAR(255)` | Required |
| `DISPLAY_NAME` | `VARCHAR(100)` | Required |
| `ROLE` | `VARCHAR(20)` | Required, `USER` 또는 `ADMIN` |
| `CREATED_AT` | `TIMESTAMPTZ` | Required, default `now()` |
| `UPDATED_AT` | `TIMESTAMPTZ` | Required, default `now()` |

## 5. `TB_POST` table 기준
| Column | Type | 제약 |
| --- | --- | --- |
| `POST_KEY` | `BIGINT GENERATED ALWAYS AS IDENTITY` | Primary Key |
| `TITLE` | `VARCHAR(200)` | Required |
| `CONTENT` | `TEXT` | Required |
| `USER_KEY` | `BIGINT` | Required, `TB_USER(USER_KEY)` Foreign Key |
| `CREATED_AT` | `TIMESTAMPTZ` | Required, default `now()` |
| `UPDATED_AT` | `TIMESTAMPTZ` | Required, default `now()` |

## 6. 결정 사항
- table 이름은 `TB_USER`, `TB_POST`처럼 `TB_` prefix를 사용한다.
- column 이름은 `USER_KEY`, `POST_KEY`, `USERNAME`, `TITLE`처럼 `TB_` prefix를 사용하지 않는다.
- application 접속 role은 schema/table/sequence DML 권한을 받지만 seed 로그인 사용자 row와는 별도로 관리한다.

## 7. 결정 근거
- **결정 근거**: 본 문서는 table prefix 규칙 확정에 따라 `DSN-SPEC-001-v0.3.md`를 대체한다.
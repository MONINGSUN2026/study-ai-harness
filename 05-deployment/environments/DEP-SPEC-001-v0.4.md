# 인프라 설계 명세

## 메타
- **상태**: Decided
- **버전**: v0.4
- **작성일**: 2026-07-21
- **책임자**: MONINGSUN
- **결정권자**: MONINGSUN

## 관련 문서
- `../../02-design/database/DSN-SPEC-001-v0.4.md`
- `../../03-development/infrastructure/DEV-PLAN-001-v0.4.md`
- `DEP-SPEC-001-v0.3.md`

## 1. 목적
Docker Compose 기반 local PostgreSQL infra와 최초 초기화 script 기준을 정의한다.

## 2. 생성 파일
| 파일 | 목적 | 추적 여부 |
| --- | --- | --- |
| `docker-compose.local.yml` | local Docker Compose 설정 | 추적 |
| `.env` | 공통 기본값 | 추적 |
| `.env.development` | 개발환경 override template | 추적 |
| `.env.production` | 운영환경 override template | 추적 |
| `.env.local` | 개인 local secret 및 override | 추적 금지, 생성 제외 |
| `postgres/init/01-init-schema.sh` | application role, table, 권한 초기화 | 추적 |
| `postgres/init/02-seed-data.sh` | 기본 사용자와 게시글 seed data 생성 | 추적 |

## 3. Docker Compose service 기준
| Service | 역할 | Host Port | Container Port | 실행 여부 |
| --- | --- | --- | --- | --- |
| `db` | PostgreSQL | `8000` | `5432` | 설정 생성 및 정적 검증 |
| `backend` | Backend API | `8011` | 소스 생성 후 확정 | 이번 설정에서 제외 |
| `frontend` | Frontend | `8012` | 소스 생성 후 확정 | 이번 설정에서 제외 |

## 4. PostgreSQL init 기준
- `docker-compose.local.yml`은 `./postgres/init:/docker-entrypoint-initdb.d:ro` mount를 사용한다.
- PostgreSQL 공식 entrypoint는 빈 data volume 최초 생성 시점에 `01-*`, `02-*` 파일명 정렬 순서대로 script를 실행한다.
- `01-init-schema.sh`는 `DB_APP_USERNAME`, `DB_APP_PASSWORD`, `POSTGRES_DB`, `POSTGRES_USER` 필수값을 검증한다.
- `01-init-schema.sh`는 `DB_APP_USERNAME` login role이 없으면 생성한다.
- `01-init-schema.sh`는 `public` schema에 `TB_USER`, `TB_POST` table을 생성한다.
- `01-init-schema.sh`는 app role에 database connect, schema usage, table DML, sequence usage 권한을 부여한다.
- `02-seed-data.sh`는 관리자 사용자 1명, 일반 사용자 1명, 기본 게시글을 생성한다.
- seed insert는 중복 실행되어도 동일 사용자 row를 갱신하고 게시글 중복 생성을 피한다.

## 5. 환경변수 기준
| 변수 | 목적 |
| --- | --- |
| `DB_NAME` | database name, 기본값 `TEST_BOARD` |
| `DB_HOST` | database host |
| `DB_PORT` | local host database port |
| `DB_DBA_USERNAME` | DBA role username placeholder |
| `DB_DBA_PASSWORD` | DBA role password placeholder |
| `DB_APP_USERNAME` | application role username placeholder |
| `DB_APP_PASSWORD` | application role password placeholder |
| `BACKEND_PORT` | backend host port, 기본값 `8011` |
| `FRONTEND_PORT` | frontend host port, 기본값 `8012` |

## 6. 보안 기준
- 실제 secret은 `.env.local` 또는 배포 환경 secret 관리 방식으로만 주입한다.
- tracked env 파일에는 placeholder만 기록한다.
- `.env.local`은 사용자가 직접 만들며 repository에 추적하지 않는다.
- seed script와 공식 문서에는 원문 비밀번호를 기록하지 않는다.
- seed 비밀번호는 backend 인증 구현에서 사용할 hash 알고리즘 확정 전까지 bcrypt hash placeholder로 기록한다.

## 7. 검증 기준
- 정적 검증은 `docker compose --env-file .env --env-file .env.development -f docker-compose.local.yml config`로 수행한다.
- 최초 초기화 검증은 빈 data volume에서 `db` service를 기동해 init script failure가 없는지 확인한다.
- DB 검증은 `TB_USER`, `TB_POST` table 구조, seed row, app role DML 권한을 확인한다.
- PostgreSQL init script는 data volume 최초 생성 시에만 실행되므로 재검증 시 volume 삭제가 필요하다.

## 8. 결정 근거
- **결정 근거**: 본 문서는 schema init과 seed init 구조 확정에 따라 `DEP-SPEC-001-v0.3.md`를 대체한다.
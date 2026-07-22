# 인프라 개발 계획서

## 메타
- **상태**: Decided
- **버전**: v0.4
- **작성일**: 2026-07-21
- **책임자**: MONINGSUN
- **결정권자**: MONINGSUN

## 관련 문서
- `../../02-design/database/DSN-SPEC-001-v0.4.md`
- `../../05-deployment/environments/DEP-SPEC-001-v0.4.md`
- `DEV-PLAN-001-v0.3.md`

## 1. 목적
infra developer가 Docker Compose 기반 local PostgreSQL schema init과 seed init을 생성하기 위한 작업 범위와 완료 기준을 정의한다.

## 2. 작업 범위
| ID | 작업 | 완료 기준 |
| --- | --- | --- |
| INF-DEV-1 | Docker Compose local 설정 유지 | `../../05-deployment/environments/docker-compose.local.yml`이 `postgres/init` mount를 유지 |
| INF-DEV-2 | PostgreSQL schema init script 생성 | `../../05-deployment/environments/postgres/init/01-init-schema.sh` 생성 |
| INF-DEV-3 | PostgreSQL seed init script 생성 | `../../05-deployment/environments/postgres/init/02-seed-data.sh` 생성 |
| INF-DEV-4 | table naming 반영 | `TB_USER`, `TB_POST` table 생성 및 column prefix 미사용 |
| INF-DEV-5 | app role 권한 반영 | `DB_APP_USERNAME` role 생성 및 table/sequence DML 권한 부여 |
| INF-DEV-6 | seed data 반영 | 관리자/일반 사용자와 기본 게시글 insert |
| INF-DEV-7 | 정적 검증 | compose config rendering 가능 |
| INF-DEV-8 | secret 검증 | tracked 파일과 문서에 실제 원문 secret 없음 |

## 3. 제외 범위
- backend/frontend runnable service 생성
- backend 인증 hash 알고리즘 최종 확정
- 실제 secret 값 확정
- `.env.local` 생성, 수정, 조회

## 4. 검증 계획
- `docker compose --env-file .env --env-file .env.development -f docker-compose.local.yml config`
- 빈 PostgreSQL data volume에서 `docker compose --env-file .env --env-file .env.development -f docker-compose.local.yml up -d db`
- `docker compose --env-file .env --env-file .env.development -f docker-compose.local.yml logs db`로 init script 오류 확인
- `TB_USER`, `TB_POST` table 구조와 seed data 확인
- `DB_APP_USERNAME` role 권한 확인

## 5. 인계 기준
- 생성된 설정 파일은 `05-deployment/environments/` 아래에 둔다.
- PostgreSQL init script는 data volume 최초 생성 시에만 실행된다.
- 재검증이 필요하면 volume 삭제 후 다시 실행한다.

## 6. 결정 근거
- **결정 근거**: 본 문서는 schema init과 seed init 완료 기준 확정에 따라 `DEV-PLAN-001-v0.3.md`를 대체한다.
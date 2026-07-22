# 인프라 설계 명세

## 메타
- **상태**: Superseded
- **버전**: v0.3
- **작성일**: 2026-07-21
- **책임자**: MONINGSUN
- **결정권자**: MONINGSUN

## 관련 문서
- `../../00-governance/reviews/GOV-REPORT-006-v0.1.md`
- `../../00-governance/agents/agent-dev-infra-developer-v0.1.md`
- `../../03-development/infrastructure/DEV-PLAN-001-v0.3.md`
- `DEP-SPEC-001-v0.2.md`

## 1. 목적
Docker Compose 기반 local infra 설정 파일과 env 파일 분리 기준을 정의한다. 이번 범위는 설정 파일 생성이며 실행은 제외한다.

## 2. 생성 파일
| 파일 | 목적 | 추적 여부 |
| --- | --- | --- |
| `docker-compose.local.yml` | local Docker Compose 설정 | 추적 |
| `.env` | 공통 기본값 | 추적 |
| `.env.development` | 개발환경 override template | 추적 |
| `.env.production` | 운영환경 override template | 추적 |
| `.env.local` | 개인 local secret 및 override | 추적 금지, 생성 제외 |
| `postgres/init/01-create-app-role.sh` | application role 초기화 | 추적 |

## 3. Docker Compose service 기준
| Service | 역할 | Host Port | Container Port | 실행 여부 |
| --- | --- | --- | --- | --- |
| `db` | PostgreSQL | `8000` | `5432` | 설정 생성 |
| `backend` | Backend API | `8011` | 소스 생성 후 확정 | 이번 설정에서 제외 |
| `frontend` | Frontend | `8012` | 소스 생성 후 확정 | 이번 설정에서 제외 |

## 4. 환경변수 기준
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

## 5. 보안 기준
- 실제 secret은 `.env.local` 또는 배포 환경 secret 관리 방식으로만 주입한다.
- tracked env 파일에는 placeholder만 기록한다.
- `.env.local`은 사용자가 직접 만들며 repository에 추적하지 않는다.
- 공식 문서와 설정 파일에는 원문 회의록의 실제 계정명과 비밀번호를 기록하지 않는다.

## 6. 실행 기준
- 이번 작업에서는 Docker Compose 실행을 수행하지 않는다.
- 실행은 backend/frontend source 연결 또는 별도 실행 요청 이후 진행한다.
- 실행 전에는 compose config rendering만 정적으로 확인한다.

## 7. 결정 근거
- **결정 근거**: 본 문서는 infra 설정 생성 범위 확정에 따라 `DEP-SPEC-001-v0.2.md`를 대체한다.
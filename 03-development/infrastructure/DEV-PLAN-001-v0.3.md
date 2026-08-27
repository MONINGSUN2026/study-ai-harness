# 인프라 개발 계획서

## 메타
- **상태**: Superseded
- **버전**: v0.3
- **작성일**: 2026-07-21
- **책임자**: MONINGSUN
- **결정권자**: MONINGSUN

## 관련 문서
- `../../00-governance/agents/agent-dev-infra-developer-v0.1.md`
- `../../05-deployment/environments/DEP-SPEC-001-v0.3.md`
- `DEV-PLAN-001-v0.2.md`

## 1. 목적
infra developer가 Docker Compose 기반 local infra 설정 파일을 생성하기 위한 작업 범위와 완료 기준을 정의한다.

## 2. 작업 범위
| ID | 작업 | 완료 기준 |
| --- | --- | --- |
| INF-DEV-1 | Docker Compose local 설정 생성 | `../../05-deployment/environments/docker-compose.local.yml` 생성 |
| INF-DEV-2 | env 파일 분리 | `../../05-deployment/environments/.env`, `../../05-deployment/environments/.env.development`, `../../05-deployment/environments/.env.production` 생성 |
| INF-DEV-3 | 개인 env 제외 | `.env.local` 미생성 및 gitignore 등록 |
| INF-DEV-4 | PostgreSQL init script 생성 | `../../05-deployment/environments/postgres/init/01-create-app-role.sh` 생성 |
| INF-DEV-5 | 정적 검증 | compose config rendering 가능 |
| INF-DEV-6 | secret 검증 | tracked 파일에 실제 secret 없음 |

## 3. 제외 범위
- Docker Compose 실행
- container 기동
- DB readiness 확인
- `.env.local` 생성
- backend/frontend runnable service 생성
- 실제 secret 값 확정

## 4. 인계 기준
- 생성된 설정 파일은 `05-deployment/environments/` 아래에 둔다.
- backend/frontend service는 소스 생성 후 별도 작업으로 연결한다.
- 실제 실행은 차후 요청에서 진행한다.

## 5. 결정 근거
- **결정 근거**: 본 문서는 infra 설정 파일 생성 작업 확정에 따라 `DEV-PLAN-001-v0.2.md`를 대체한다.
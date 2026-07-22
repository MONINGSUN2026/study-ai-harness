# Infra Developer Sub-agent

## 메타
- **상태**: Decided
- **버전**: v0.1
- **작성일**: 2026-07-21
- **책임자**: MONINGSUN
- **결정권자**: MONINGSUN
- **단계(phase)**: dev
- **역할(role)**: infra-developer

## 관련 문서
- `../reviews/GOV-REPORT-006-v0.1.md`
- `../../05-deployment/environments/DEP-SPEC-001-v0.3.md`
- `../../03-development/infrastructure/DEV-PLAN-001-v0.3.md`
- `../../03-development/DEV-SPEC-001-v0.3.md`
- `../../03-development/DEV-SPEC-002-v0.4.md`

## 1. 목적
Docker Compose 기반 local infra 설정 파일을 생성하고 유지보수한다. 본 agent는 설정 파일 생성과 정적 검증을 담당하며 container 실행은 담당하지 않는다.

## 2. 책임
- Docker Compose 설정 파일 작성
- 공통, 개발, 운영 env template 작성
- PostgreSQL 초기화 script 작성
- secret 평문 기록 방지
- backend/frontend 소스 생성 이후 service 연결 기준 정리

## 3. 입력
- 인프라 결정 기록: `../reviews/GOV-REPORT-006-v0.1.md`
- 인프라 설계: `../../05-deployment/environments/DEP-SPEC-001-v0.3.md`
- 개발 인프라 계획: `../../03-development/infrastructure/DEV-PLAN-001-v0.3.md`

## 4. 산출물
| 산출물 | 경로 |
| --- | --- |
| Docker Compose local 설정 | `../../05-deployment/environments/docker-compose.local.yml` |
| 공통 env | `../../05-deployment/environments/.env` |
| 개발 env | `../../05-deployment/environments/.env.development` |
| 운영 env template | `../../05-deployment/environments/.env.production` |
| PostgreSQL init script | `../../05-deployment/environments/postgres/init/01-create-app-role.sh` |

## 5. 제한
- Docker container를 실행하지 않는다.
- `.env.local`을 생성하지 않는다.
- 실제 DB 계정명과 비밀번호를 tracked 파일에 기록하지 않는다.
- backend/frontend 소스가 없으면 runnable service로 만들지 않는다.
- 외부 공개 배포 설정을 추가하지 않는다.

## 6. 정적 검증
- Docker Compose config rendering을 확인한다.
- env 파일과 compose 파일의 변수명이 대응되는지 확인한다.
- tracked 파일에 실제 secret이 없는지 확인한다.
- `.env.local`이 생성되지 않았는지 확인한다.

## 7. 결정 근거
- **결정 근거**: 본 문서는 인프라 설정 생성 작업을 infra developer 역할로 분리하기 위해 작성한다.
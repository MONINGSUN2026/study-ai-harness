# 인프라 개발 계획서

## 메타
- **상태**: Superseded
- **버전**: v0.2
- **작성일**: 2026-07-21
- **책임자**: MONINGSUN
- **결정권자**: MONINGSUN

## 관련 문서
- `../../00-governance/reviews/GOV-REPORT-006-v0.1.md`
- `../../05-deployment/environments/DEP-SPEC-001-v0.2.md`
- `../DEV-PLAN-001-v0.7.md`
- `DEV-PLAN-001-v0.1.md`

## 1. 목적
개발 단계에서 Docker Compose 기반 local 실행 환경을 준비하기 위한 작업 범위와 인계 기준을 정의한다.

## 2. 개발 작업 범위
| ID | 작업 | 완료 기준 |
| --- | --- | --- |
| INF-DEV-1 | Docker Compose service 초안 준비 | `db`, `backend`, `frontend` service 구성이 가능함 |
| INF-DEV-2 | PostgreSQL local 연결 기준 정리 | host `8000`, container `5432`, database `TEST_BOARD` 기준 확인 |
| INF-DEV-3 | backend 실행 포트 정리 | backend API host port `8011` 기준 확인 |
| INF-DEV-4 | frontend 실행 포트 정리 | frontend host port `8012` 기준 확인 |
| INF-DEV-5 | 환경변수 목록 정리 | DB role, port, host 관련 환경변수명이 정리됨 |
| INF-DEV-6 | DB role 분리 기준 정리 | DBA role과 application role이 분리됨 |

## 3. 제외 범위
- 공식 문서에 DB 계정명과 비밀번호 기록
- 운영 secret 값 확정
- 외부 공개 배포
- application의 DBA role 접속

## 4. 인계 기준
- Docker Compose service 이름과 port mapping을 배포 단계로 인계한다.
- DB role 분리 기준과 환경변수명을 배포 단계로 인계한다.
- PostgreSQL DDL/DCL은 DB naming 규칙을 따른다.
- 운영 서버 secret 주입 방식은 배포 또는 운영 산출물에서 확정한다.

## 5. 결정 근거
- **결정 근거**: 본 문서는 GOV-REPORT-006 v0.1 결정에 따라 `DEV-PLAN-001-v0.1.md`를 대체한다.
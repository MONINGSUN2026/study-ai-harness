# 배포 계획서

## 메타
- **상태**: Decided
- **버전**: v0.3
- **작성일**: 2026-07-21
- **책임자**: MONINGSUN
- **결정권자**: MONINGSUN

## 관련 문서
- `../00-governance/reviews/GOV-REPORT-006-v0.1.md`
- `environments/DEP-SPEC-001-v0.2.md`
- `../04-testing/test-plan/TST-PLAN-001-v0.1.md`
- `DEP-PLAN-001-v0.2.md`

## 1. 목적
Docker Compose 기반 구성으로 게시판 MVP를 local 검증 후 내부망 자체 서버에 배포하기 위한 기준을 정의한다.

## 2. 배포 기준
| 항목 | 기준 |
| --- | --- |
| 배포 방식 | Docker Compose |
| 배포 환경 | local 검증 후 내부망 자체 서버 |
| 인프라 설계 | `environments/DEP-SPEC-001-v0.2.md` |
| DB host port | `8000` |
| Backend API port | `8011` |
| Frontend port | `8012` |

## 3. 배포 전 조건
- Docker Compose service `db`, `backend`, `frontend`가 정의되어야 한다.
- PostgreSQL database `TEST_BOARD`가 준비되어야 한다.
- DBA role과 application role은 분리되어야 한다.
- application은 application role로 database에 접속해야 한다.
- DB 계정과 비밀번호는 환경변수로 주입되어야 한다.
- 자동화 테스트와 운영 직전 QA 결과가 배포 판단 자료로 정리되어야 한다.

## 4. 제외 기준
- 외부 클라우드 공개 배포
- 유료 호스팅 사용
- 공식 문서에 DB 계정명과 비밀번호 기록
- application의 DBA role 접속

## 5. 후속 조치
- 실제 Docker Compose 파일 작성 시 환경변수명은 DEP-SPEC-001 v0.2를 따른다.
- 운영 서버의 실제 secret 주입 방식은 배포 단계 세부 산출물 또는 운영 런북에서 확정한다.
- rollback 절차는 배포 전 별도 산출물로 확정한다.

## 6. 결정 근거
- **결정 근거**: 본 문서는 GOV-REPORT-006 v0.1 결정에 따라 `DEP-PLAN-001-v0.2.md`를 대체한다.
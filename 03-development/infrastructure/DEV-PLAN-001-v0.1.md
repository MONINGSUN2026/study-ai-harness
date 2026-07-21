# 인프라 개발 계획서

## 메타
- **상태**: Superseded
- **버전**: v0.1
- **작성일**: 2026-07-21
- **책임자**: MONINGSUN
- **결정권자**: MONINGSUN

## 관련 문서
- `../../05-deployment/environments/DEP-SPEC-001-v0.1.md`
- `../DEV-PLAN-001-v0.5.md`
- `../../01-planning/requirements/PLN-SPEC-001-v0.3.md`
- `../../00-governance/reviews/GOV-REPORT-004-v0.1.md`

## 1. 목적
개발 단계에서 인프라 구현 또는 설정 작업을 수행할 때 따라야 할 작업 범위와 산출물 기준을 정의한다. 인프라 운영 기준의 정본은 `../../05-deployment/environments/DEP-SPEC-001-v0.1.md`를 따른다.

## 2. 개발 작업 범위
| ID | 작업 | 완료 기준 |
| --- | --- | --- |
| INF-DEV-1 | local 실행 환경 정리 | backend/frontend와 PostgreSQL 연결 기준이 확인됨 |
| INF-DEV-2 | 세션 인증 실행 기준 정리 | local에서 로그인/로그아웃/현재 사용자 확인 가능 |
| INF-DEV-3 | 자동화 테스트 실행 환경 정리 | CRUD, 인증, 권한 자동화 테스트 실행 가능 |
| INF-DEV-4 | 내부망 배포 준비 항목 정리 | 서버, 계정, 포트, 환경 변수, rollback 항목이 배포 산출물로 인계됨 |

## 3. 제외 범위
- 외부 클라우드 공개 배포
- 유료 호스팅 사용
- 실제 비밀값 문서화
- 운영 서버 세부 설정 확정

## 4. 인계 기준
- 개발 단계는 실제 서버 정보를 확정하지 않고 필요한 항목 목록을 배포 단계로 인계한다.
- PostgreSQL DDL/DCL은 개발 단계 산출물로 작성한다.
- 실행 방법과 환경 변수 이름은 project README 또는 개발 산출물에 기록할 수 있다.

## 5. 결정 근거
- **결정 근거**: 본 문서는 `../../05-deployment/environments/DEP-SPEC-001-v0.1.md`를 개발 단계에서 참조하기 위해 작성한다.
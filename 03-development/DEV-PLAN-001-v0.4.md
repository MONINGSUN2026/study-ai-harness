# 개발 계획서

## 메타
- **상태**: Superseded
- **버전**: v0.4
- **작성일**: 2026-07-21
- **책임자**: MONINGSUN
- **결정권자**: MONINGSUN

## 관련 문서
- `../01-planning/requirements/PLN-SPEC-001-v0.3.md`
- `../01-planning/schedule/PLN-PLAN-001-v0.3.md`
- `../02-design/architecture/DSN-SPEC-001-v0.3.md`
- `../02-design/ui-ux/DSN-SPEC-001-v0.3.md`
- `infrastructure/DEV-PLAN-001-v0.1.md`
- `../04-testing/test-plan/TST-PLAN-001-v0.1.md`
- `../05-deployment/DEP-PLAN-001-v0.2.md`
- `../05-deployment/environments/DEP-SPEC-001-v0.1.md`
- `DEV-PLAN-001-v0.3.md`

## 1. 개발 완료 기준
개발 단계의 완료 기준은 문서 완료가 아니라 2026-07-31까지 운영 배포가 가능한 실행 가능한 MVP를 준비하는 것이다.

## 2. 개발 기준
| 항목 | 기준 |
| --- | --- |
| UI | 기능 중심, 디자인 비용 최소화, 편의성 중심 배치 |
| 테스트 | 자동화 테스트 포함, 운영 직전 일부 수동 QA 수행 |
| 인프라 | local 검증 후 내부망 자체 서버 배포 가능한 구조 준비 |
| 배포 | `../05-deployment/DEP-PLAN-001-v0.2.md` 기준 |
| 완료일 | 2026-07-31 |

## 3. 인프라 인계 기준
- PostgreSQL 연결 기준을 local에서 검증한다.
- 세션 기반 인증 실행 기준을 local에서 검증한다.
- 서버 식별 정보, 실행 계정, 포트, 환경 변수, rollback 항목은 배포 단계로 인계한다.
- 비밀값은 문서 본문에 평문으로 기록하지 않는다.

## 4. 테스트 인계 기준
- 자동화 테스트 대상은 게시글 CRUD, 인증, 권한 시나리오를 우선한다.
- QA는 자동화 테스트 이후 운영 직전에 핵심 사용자 흐름 중심으로 수행한다.

## 5. 결정 근거
- **결정 근거**: 본 문서는 인프라 설계 착수에 따라 `DEV-PLAN-001-v0.3.md`를 대체한다.
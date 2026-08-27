# 개발 계획서

## 메타
- **상태**: Superseded
- **버전**: v0.3
- **작성일**: 2026-07-21
- **책임자**: MONINGSUN
- **결정권자**: MONINGSUN

## 관련 문서
- `../01-planning/requirements/PLN-SPEC-001-v0.3.md`
- `../01-planning/schedule/PLN-PLAN-001-v0.3.md`
- `../02-design/ui-ux/DSN-SPEC-001-v0.3.md`
- `../04-testing/test-plan/TST-PLAN-001-v0.1.md`
- `../05-deployment/DEP-PLAN-001-v0.1.md`
- `../00-governance/reviews/GOV-REPORT-004-v0.1.md`
- `DEV-PLAN-001-v0.2.md`

## 1. 개발 완료 기준
개발 단계의 완료 기준은 문서 완료가 아니라 2026-07-31까지 운영 배포가 가능한 실행 가능한 MVP를 준비하는 것이다.

## 2. 개발 기준
| 항목 | 기준 |
| --- | --- |
| UI | 기능 중심, 디자인 비용 최소화, 편의성 중심 배치 |
| 테스트 | 자동화 테스트 포함, 운영 직전 일부 수동 QA 수행 |
| 배포 | local 실행 검증 후 내부망 자체 서버 운영 배포 완료 |
| 완료일 | 2026-07-31 |

## 3. 인계 기준
- 자동화 테스트 대상은 게시글 CRUD, 인증, 권한 시나리오를 우선한다.
- QA는 자동화 테스트 이후 운영 직전에 핵심 사용자 흐름 중심으로 수행한다.
- 운영 배포 판단에 필요한 실행 방법, 환경 변수, DB 연결 정보, rollback 기준은 배포 산출물에 연결한다.

## 4. 결정 근거
- **결정 근거**: 본 문서는 `GOV-REPORT-004-v0.1.md` 결정에 따라 `DEV-PLAN-001-v0.2.md`를 대체한다.
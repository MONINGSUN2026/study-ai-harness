# 기획 리스크 보고서

## 메타
- **상태**: Superseded
- **버전**: v0.2
- **작성일**: 2026-07-20
- **책임자**: MONINGSUN
- **결정권자**: MONINGSUN

## 관련 문서
- `../charter/PLN-CHARTER-001-v0.2.md`
- `../requirements/PLN-SPEC-001-v0.2.md`
- `../schedule/PLN-PLAN-001-v0.2.md`
- `../budget/PLN-PLAN-001-v0.2.md`
- `../../00-governance/reviews/GOV-REPORT-003-v1.0.md`
- `PLN-REPORT-001-v0.1.md`

## 1. 리스크 목록
| ID | 리스크 | 영향 | 대응 |
| --- | --- | --- | --- |
| R-1 | POC 후 기술 스택 부적합 확인 | 설계와 개발 일정 재조정 | POC 결과를 별도 결정 기록으로 남기고 후보 기술을 재검토한다. |
| R-2 | 관리자 삭제 권한 반영 누락 | 권한 테스트 실패 | 요구사항, API, UI, 테스트 문서에 관리자 삭제 기준을 일관되게 반영한다. |
| R-3 | PostgreSQL local 환경 준비 지연 | 개발 착수 지연 | 개발 단계에서 DDL/DCL 작성 범위와 local DB 준비 절차를 분리한다. |
| R-4 | 내부망 자체 서버 배포 환경 미확정 | 배포 준비 지연 | 배포 단계에서 서버 접근, 포트, 실행 계정, rollback 기준을 별도 문서화한다. |
| R-5 | 다음 회의 안건 미결 | 테스트/UI/완료 기준 불명확 | `GOV-REPORT-004-v0.1.md`의 안건을 다음 회의에서 결정한다. |

## 2. 결정 근거
- **결정 근거**: 본 문서는 `GOV-REPORT-003-v1.0.md` 결정에 따라 `PLN-REPORT-001-v0.1.md`를 대체한다.
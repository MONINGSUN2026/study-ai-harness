# ADR-001: repository 전략 결정

## 메타
- **상태**: Decided
- **버전**: v0.2
- **작성일**: 2026-07-20
- **책임자**: MONINGSUN
- **결정권자**: MONINGSUN

## 관련 문서
- `../../01-planning/requirements/PLN-SPEC-001-v0.2.md`
- `../../00-governance/reviews/GOV-REPORT-003-v1.0.md`
- `DSN-ADR-001-v0.1.md`

## 1. 맥락
회의에서는 기존 monorepo 결정을 유지하되, 현재 directory 구조에서 source와 docs를 각각 관리하기로 했다. 각 project 내부 README.md는 개발자 및 유지보수 편의를 위해 project 내용 중심으로 작성한다.

## 2. 결정
게시판 MVP는 monorepo 전략을 유지한다.

| 영역 | 기준 |
| --- | --- |
| PMO docs | `00-governance/` ~ `06-operation/` 단계별 문서 구조에서 관리 |
| Source | repository 내부 별도 source directory에서 관리 |
| Project README | 각 project 내부에 개발자 및 유지보수 편의 목적의 README.md 작성 허용 |
| 중복 관리 | PMO 문서와 project README의 내용이 일부 중복되더라도 목적이 다르면 허용 |

## 3. 대안
| 대안 | 채택하지 않은 이유 |
| --- | --- |
| docs와 source repository 분리 | 단기 MVP에서 결정 추적과 구현 변경 연결 비용이 증가한다. |
| project README 작성 금지 | 개발자와 유지보수자가 project 내부에서 필요한 실행·구조 정보를 바로 확인하기 어렵다. |

## 4. 결과
- 기존 monorepo 결정은 유지한다.
- PMO 문서는 공식 결정과 단계 산출물 중심으로 관리한다.
- project README는 구현 project 내부의 실행, 구조, 유지보수 정보를 보조한다.

## 5. 결정 근거
- **결정 근거**: 본 문서는 `GOV-REPORT-003-v1.0.md` 결정에 따라 `DSN-ADR-001-v0.1.md`를 대체한다.
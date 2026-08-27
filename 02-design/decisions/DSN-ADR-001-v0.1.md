# ADR-001: repository 전략 결정

## 메타
- **상태**: Superseded
- **버전**: v0.1
- **작성일**: 2026-07-20
- **책임자**: MONINGSUN
- **결정권자**: MONINGSUN

## 관련 문서
- `../../01-planning/charter/PLN-CHARTER-001-v0.1.md`
- `../../01-planning/requirements/PLN-SPEC-001-v0.1.md`
- `../../01-planning/schedule/PLN-PLAN-001-v0.1.md`
- `../../01-planning/risks/PLN-REPORT-001-v0.1.md`

## 1. 맥락
게시판 MVP는 Java/Spring Boot/Spring Security 기반 백엔드와 React/Next.js 기반 프론트엔드를 검토 대상으로 둔다. 전체 프로젝트 일정은 1개월 이내이며, 개발 수행 기간은 1~3일로 제한된다. 따라서 초기 설정 비용, 변경 추적성, 문서 산출물 연결성, 단기 개발 속도를 우선 고려해야 한다.

## 2. 결정
게시판 MVP는 **monorepo** 전략을 채택한다.

초기 repository 구조는 다음 기준을 따른다.

| 영역 | 기준 경로 | 설명 |
| --- | --- | --- |
| 백엔드 | `backend/` | Spring Boot API, 인증/인가, 게시글 도메인 구현 위치 |
| 프론트엔드 | `frontend/` | Next.js 화면, 라우팅, API 연동 구현 위치 |
| 문서 | `00-governance/` ~ `06-operation/` | PMO 단계별 산출물 정본 위치 |
| 공통 도구 | `scripts/` 또는 단계별 scripts 문서 | 문서 검증, 로컬 실행 보조 도구가 결정될 경우 사용 |

백엔드와 프론트엔드의 빌드 도구는 각 하위 경로 내부에서 독립적으로 관리하되, 이슈·문서·결정 기록은 단일 repository에서 추적한다.

## 3. 대안
| 대안 | 채택하지 않은 이유 |
| --- | --- |
| 백엔드와 프론트엔드 개별 repository | 독립 배포와 권한 분리에는 유리하지만, 1~3일 개발 기간에서 초기 설정과 변경 추적 비용이 증가한다. |
| 문서 repository와 구현 repository 분리 | PMO 산출물 정본과 구현 변경의 연결이 약해져 요구사항 ID 기반 추적성이 낮아진다. |

## 4. 영향
- 기획 요구사항 `FR-DOC-14`, `NFR-7`, `AC-9`의 repository 전략 결정 사항을 충족한다.
- 개발 단계는 단일 repository 안에서 백엔드·프론트엔드 변경을 함께 추적한다.
- 배포 단계에서 독립 배포가 필요하다고 결정되면 배포 산출물에서 빌드·릴리스 단위를 별도로 정의한다.
- 권한 분리가 필요한 조직 구조로 확대될 경우 신규 ADR로 개별 repository 전환 여부를 재검토한다.

## 5. 결정 근거
- **결정 근거**: 본 문서는 Decided 상태로 제출되며, 설계 단계 repository 전략 결정 기록으로 관리한다.

# 게이트 리뷰 폐지 및 결정 기록 전환

## 메타
- **상태**: Decided
- **버전**: v1.0
- **일자**: 2026-07-20
- **책임자**: MONINGSUN
- **결정권자**: MONINGSUN

## 1. 결정 사항
- 게이트 리뷰 정책을 폐지한다.
- `Draft → In Review → Approved` 상태 전이 규칙을 폐지한다.
- 정식 문서는 회의 또는 담당자 판단으로 결정된 사항만 작성한다.
- 정식 문서 상태값은 `Decided`, `Superseded`, `Archived` 만 사용한다.

## 2. 배경
회의에서 단계 전환 검토 절차보다 확정된 결정의 기록과 추적을 우선하기로 했다. 이에 따라 대기 또는 검토 중 상태를 별도 산출물로 관리하지 않는다.

## 3. 적용 범위
- `AGENTS.md` 핵심 규칙
- `README.md` 상세 절차
- `00-governance/templates/` 템플릿
- 기존 기획, 개발, 거버넌스 산출물의 상태 및 게이트 리뷰 참조 문구

## 4. 영향받는 문서
- `AGENTS.md`
- `README.md`
- `00-governance/templates/tpl-gov-decision-record.md`
- `01-planning/` 하위 기획 산출물
- `03-development/DEV-PLAN-001-v0.1.md`
- `00-governance/agents/` 및 `00-governance/skills/` 하위 운영 지침

## 5. 후속 조치
- 새 산출물 작성 시 미결정 초안은 정식 문서로 등록하지 않는다.
- 기존 문서의 `승인자` 메타는 `결정권자`로 대체한다.
- 과거 게이트 리뷰 문서는 역사 기록으로만 보존하고 현행 절차로 사용하지 않는다.

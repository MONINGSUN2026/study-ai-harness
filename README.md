# README.md — 문서관리 상세 참고

이 문서는 `AGENTS.md` 의 핵심 규칙을 보충하는 **상세 참고 문서**입니다.
규칙 자체(명명·버전·상태·변경관리)는 `AGENTS.md` 를 따르고, 이 문서는 배경/절차/구체적 항목을 설명합니다.

## 1. 폴더 구조 (단계)

| 단계 | 경로 | 한 줄 요약 |
| --- | --- | --- |
| 거버넌스 | `00-governance/` | 정책, 템플릿, 결정 기록 |
| 기획 | `01-planning/` | 헌장, 이해관계자, 요구사항, 일정, 예산, 리스크 |
| 설계 | `02-design/` | 아키텍처, UI/UX, DB, API, ADR |
| 개발 | `03-development/` | 백엔드, 프론트엔드, 인프라, 스크립트 |
| 테스트 | `04-testing/` | 테스트 계획, 케이스, 결과, 자동화 |
| 배포 | `05-deployment/` | CI/CD, 환경, 릴리스 노트, 롤백 |
| 운영 | `06-operation/` | 모니터링, 인시던트, 런북, 유지보수 |

## 2. 단계별 산출물 상세

### 00-governance/
- `policies/` — PMO 정책, 표준, 규정
- `templates/` — 문서 템플릿 모음 (사용 시 복제하여 각 단계에 작성)
- `reviews/` — 과거 게이트 리뷰 기록 및 현행 결정 기록 보관 위치

### 01-planning/
- `charter/` — 프로젝트 헌장(정의서)
- `stakeholders/` — 이해관계자 분석, RACI
- `requirements/` — 요구사항 정의서 (BRS/SRS)
- `schedule/` — WBS, 마일스톤, 간트차트
- `budget/` — 예산, 비용 산정
- `risks/` — 리스크 등록부, 대응 계획

### 02-design/
- `architecture/` — 시스템 아키텍처, 컴포넌트/시퀀스 다이어그램
- `ui-ux/` — 와이어프레임, 스토리보드, 디자인 시스템
- `database/` — ERD, 스키마 정의
- `api/` — API 명세 (OpenAPI/AsyncAPI 등)
- `decisions/` — ADR (Architecture Decision Records)

### 03-development/
- `backend/` — 백엔드 모듈/서비스별 산출물
- `frontend/` — 프론트엔드 산출물
- `infrastructure/` — IaC (Terraform, Ansible 등)
- `scripts/` — 유틸리티, 마이그레이션 스크립트

### 04-testing/
- `test-plan/` — 테스트 전략/계획서
- `test-cases/` — 테스트 케이스
- `reports/` — 테스트 결과 리포트
- `automation/` — 자동화 테스트 스크립트

### 05-deployment/
- `ci-cd/` — 파이프라인 정의서
- `environments/` — dev/staging/prod 환경 설정
- `release-notes/` — 릴리스 노트
- `rollback/` — 롤백 절차 및 이력

### 06-operation/
- `monitoring/` — 모니터링/알람 설정, 대시보드 정의
- `incidents/` — 인시던트 보고서, 사후 분석
- `runbooks/` — 운영 매뉴얼, 장애 대응 절차
- `maintenance/` — 정기 점검, 패치 이력

## 3. 문서 위치 결정 절차

1. 산출물의 본질이 어느 단계에 속하는지 판단합니다.
2. 본질이 두 단계 이상이라면 **더 가까운 단계**에 둡니다.
   - 운영 중 발견된 결함 보고 → `06-operation/incidents/`
   - 설계 변경 결정 → `02-design/decisions/`
3. 템플릿은 `00-governance/templates/` 에서 복제하여 사용합니다. 원본은 그대로 둡니다.
4. 새 단계/하위 폴더가 필요하면 결정권자가 결정한 뒤 해당 결정 내용을 문서로 남깁니다.

## 4. 단계 간 연결 절차

한 단계에서 만든 산출물이 다음 단계의 입력이 될 때, **복사하지 않고 참조**합니다.

- 원본은 작성된 단계에 그대로 둡니다.
- 후속 단계 문서 상단의 "관련 문서" 섹션에 상대 경로로 링크합니다.
- 단계 전환을 위한 게이트 리뷰는 작성하지 않습니다.
- 범위, 일정, 예산, 기술 선택, repository 전략처럼 실제로 결정된 사항만 `GOV-REPORT` 또는 해당 단계 산출물에 기록합니다.

## 5. 그 외 보충 항목

- **문서 및 프로젝트 파일 인코딩**은 UTF-8을 기본으로 사용합니다.
- **CODE CONVENTION**은 `03-development/CODE-CONVENTIONS.md`로 관리합니다.
- **빈 단계 폴더**는 향후 산출물이 들어갈 자리입니다. 의도된 빈 폴더이므로 함부로 삭제하지 않습니다.
- 향후 Git 도입 시 빈 폴더 보존을 위해 `.gitkeep` 추가가 필요할 수 있습니다 (현 단계에서는 생성하지 않음).

## 6. 사용 가능한 템플릿

`00-governance/templates/` 에서 복제하여 사용합니다.

| 템플릿 | 영역 | 용도 |
| --- | --- | --- |
| `tpl-gov-decision-record.md` | 00-governance | 회의 또는 담당자 판단으로 확정된 결정 기록 |
| `tpl-pln-charter.md` | 01-planning | 프로젝트 헌장 |
| `tpl-dsn-adr.md` | 02-design | ADR (설계 결정 기록) |
| `tpl-dev-module-readme.md` | 03-development | 모듈 README |
| `tpl-tst-plan.md` | 04-testing | 테스트 계획서 |
| `tpl-dep-release-notes.md` | 05-deployment | 릴리스 노트 |
| `tpl-ops-runbook.md` | 06-operation | 런북 |

사용 절차:

1. `00-governance/templates/<템플릿>.md` 를 해당 단계 폴더로 복사합니다.
2. 파일명을 AGENTS.md 명명 규칙에 맞춰 변경합니다. 예: `PLN-CHARTER-001-v0.1.md`
3. 메타(상태, 버전, 일자, 책임자, 결정권자)를 채우고 본문에는 확정된 결정만 작성합니다.

## 7. Sub-agent 및 Skill 배치 (하이브리드)

이 프로젝트는 여러 agent 도구를 함께 사용합니다. Sub-agent와 Skill 정본은 `00-governance/` 아래에 두고, 각 agent 도구의 자동 인식 진입점이 프로젝트 루트에서 정본에 연결됩니다.

| 구분 | 정본 |
| --- | --- |
| Sub-agent | `00-governance/agents/` |
| Skill | `00-governance/skills/` |

진입점 (실제 사용 예시):

| agent 도구 | 진입점 (link) |
| --- | --- |
| Claude Code | `.claude/agents/`, `.claude/skills/` |

- 진입점은 **Junction** 으로 정본에 연결되어 있습니다 (Windows 일반 사용자 권한으로 생성 가능).
- 새 agent 도구 도입 시 동일한 방식으로 junction을 추가하고, 위 진입점 테이블에 행을 추가합니다.
- 모든 작성·수정·버전 관리는 **정본 경로**에서만 수행합니다. 진입점 경로는 절대 직접 수정하지 않습니다.

명명 규칙:

- Sub-agent: `agent-<phase>-<role>-v<major>.<minor>.md`
  - 예: `agent-pln-planner-v1.0.md`, `agent-tst-runner-v1.0.md`
- Skill: `<skill-name>/SKILL.md`
  - 예: `feature-test/SKILL.md`, `skill-tst-run-integration-test/SKILL.md`

작성된 sub-agent / skill 도 AGENTS.md 의 명명·버전·상태·변경관리 규칙을 그대로 따릅니다.

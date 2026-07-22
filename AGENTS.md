# AGENTS.md — PMO 문서관리 핵심 규칙

상세 항목은 `README.md` 를 참조합니다.

## 1. 명명 규칙

- 파일명: `<단계코드>-<문서유형>-<식별자>-v<버전>.<ext>`
- 단계코드: `PLN` `DSN` `DEV` `TST` `DEP` `OPS` `GOV`
- 문서유형: `CHARTER` `SPEC` `PLAN` `REPORT` `ADR` `RUNBOOK`
- 예: `PLN-CHARTER-001-v1.0.md`
- 폴더는 소문자 + 하이픈(`-`)
- 공백·한글·특수문자 파일명 금지

## 2. 버전 규칙

- `vMAJOR.MINOR` (MAJOR=전면 개편, MINOR=부분 수정)
- 이전 버전은 `<파일명>-archived-v<old>.<ext>` 로 보존

## 3. 상태(Status) 규칙

- 문서 상단 메타에 `Decided` / `Superseded` / `Archived` 중 하나를 명시합니다.
- `Draft`, `In Review`, `Approved` 상태는 사용하지 않습니다.
- 아직 결정되지 않은 논의, 검토 메모, 임시 초안은 정식 산출물로 등록하지 않습니다.

## 4. 변경관리

- 게이트 리뷰와 단계 전환 절차는 폐지합니다.
- 정식 문서는 회의 또는 담당자 판단으로 결정된 사항만 기록합니다.
- 결정 변경 시 기존 문서는 `Superseded` 또는 `Archived` 로 전환하고, 새 버전 문서에 변경된 결정을 기록합니다.
## 5. Scope 규칙

- `.env.*` 파일은 민감 정보 또는 환경별 설정을 포함할 수 있으므로 자동화 agent가 읽거나 수정하지 않습니다.
- `.env`, `.env.development`, `.env.production` 등 환경 파일의 생성·수정·조회는 명시적 요청이 있을 때만 수행합니다.
- `.env.local` 은 사용자 또는 개발자가 직접 관리하며, agent가 생성·수정·조회하지 않습니다.
- 환경 변수 목록이나 예시는 공식 문서에 변수명 중심으로 기록하고, 실제 값은 기록하지 않습니다.
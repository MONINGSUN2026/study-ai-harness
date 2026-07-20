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

문서 상단 메타에 `Draft` / `In Review` / `Approved` / `Superseded` / `Archived` 중 하나를 명시합니다.

## 4. 변경관리

`Draft` → `In Review` → `Approved`. 단계 전환은 게이트 리뷰를 통과해야 합니다.
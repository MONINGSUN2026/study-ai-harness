---
name: skill-gov-commit-classify
description: git 변경 이력을 문서 단락과 디렉터리 단위로 분류하고, Conventional Commits 형식으로 부분 스테이징 및 커밋을 수행하는 거버넌스 스킬 (auto mode)
---

# Commit Classify - git 변경 이력 분류/커밋 Skill SPEC

## 메타

- **상태**: Decided
- **버전**: v0.2
- **작성일**: 2026-07-20
- **최종갱신일**: 2026-07-23
- **대체 사유**: Auto mode 도입. §2.1 의 정보 조회·스테이징·커밋 카테고리(★)는 사용자 확인 없이 즉시 실행. v0.1 archived 사본은 보관하지 않음 (git history 참조).
- **책임자**: MONINGSUN
- **결정권자**: MONINGSUN
- **인코딩**: UTF-8

## 1. 목적

이 skill은 git 변경 이력을 의미 단위로 분류하고, Conventional Commits 형식의 커밋 메시지로 커밋을 수행하기 위한 기준을 정의한다.

**본 skill 은 auto mode 로 동작한다.** §2.1 의 ★ 표시 카테고리(정보 조회·스테이징·커밋) 명령어는 사용자 확인 없이 즉시 실행하며, 분류 결과는 커밋 메시지와 작업 로그에서 확인한다. 되돌리기(rollback) 카테고리는 §7 의 예외 상황에서만 사용한다.

핵심 목적은 다음과 같다.

1. 변경 파일을 수집하고 변경 내용을 단락 또는 디렉터리 단위로 분류한다.
2. 같은 목적의 변경은 하나의 커밋으로 묶고, 목적이 다른 변경은 분리한다.
3. 커밋 메시지는 Conventional Commits v1.0.0 형식으로 작성한다.
4. **Auto mode**: 정보 조회(§2.1 ★), 스테이징(§2.1 ★), 커밋(§2.1 ★) 명령어는 사용자 확인 없이 즉시 실행한다.
5. 부분 스테이징을 사용해 의도하지 않은 변경이 함께 커밋되지 않도록 한다.

## 2. 범위

### 2.1 포함 (In Scope)

#### ★ 정보 조회 (auto mode, 사용자 확인 없이 즉시 실행)

- `git status --porcelain` 기반 변경 파일 수집
- `git status`, `git status -u` 로 미추적 파일 강제 표시
- 수정 파일의 `git diff <path>` 분석
- `git diff --cached --stat` 으로 스테이징 결과 검증
- `git log --oneline`, `git log -1 --stat`, `git log -1 --stat -M` 로 이력/포함 파일 검증

#### ★ 스테이징 (auto mode)

- 수정/신규 파일: `git add <path>`, `git add -p <path>`, `git apply --cached`
- 디렉터리 단위 일괄: `git add <dir>/`
- 삭제 파일: `git add -u <path>`, `git add -u` (그룹 전체 삭제만일 때)

#### ★ 커밋 (auto mode)

- `git commit -m "<subject>" -m "<body>"`, `git commit -F <file>`

#### 분류 절차 (auto mode 의 일부)

- 수정, 신규, 삭제 파일의 변경 목적 분류
- 문서 파일의 `##` heading 또는 빈 줄 기준 단락 분류
- 규모가 크거나 별도 구분이 필요한 변경의 디렉터리 단위 분류
- Conventional Commits 형식의 커밋 메시지 초안 작성

#### 되돌리기 (rollback, §7 예외 시)

- `git restore --staged <path>`

### 2.2 제외 (Out of Scope)

- `git push`
- 원격 fetch/pull
- 브랜치 생성, 병합, 삭제
- `git stash`, `git rebase`, `git commit --amend`
- `--force` 류 명령
- GPG/SSH 서명 설정, hook 설치 또는 편집
- `.gitignore` 편집, LFS 등록
- `git rm` (삭제 반영은 `git add -u` 로 통일)

## 3. 기본 원칙

- 모든 파일 읽기와 쓰기는 UTF-8을 기준으로 한다.
- Windows 환경에서는 한글 경로와 메시지가 깨지지 않도록 `git config core.quotepath off` 상태를 권장한다.
- **Auto mode**: §2.1 의 ★ 표시 카테고리(정보 조회/스테이징/커밋)는 사용자 확인 없이 즉시 실행한다.
- 문서 변경은 기본적으로 단락 단위로 분류한다.
- 변경 규모가 크거나 기능·역할·소유 경계가 분명한 경우에는 디렉터리 단위로 분류한다.
- 삭제 파일은 `git rm`으로 처리하지 않는다. 삭제 반영은 `git add -u <path>` 또는 필요 시 `git add -u`를 사용한다.
- push는 하지 않는다.

## 4. 분류 기준

### 4.1 기본 분류: 단락 단위

문서 파일은 기본적으로 단락 단위로 분류한다.

- Markdown 문서는 `##` heading을 우선 기준으로 삼는다.
- `##` heading이 없거나 변경 범위가 작으면 빈 줄로 구분된 문단을 기준으로 삼는다.
- 같은 heading 또는 같은 문단 목적의 변경은 하나의 그룹으로 묶는다.
- 같은 파일 안에서도 목적이 다르면 서로 다른 그룹으로 분리한다.

### 4.2 예외 분류: 디렉터리 단위

다음 경우에는 단락 단위보다 디렉터리 단위 분류를 우선한다.

- 여러 파일이 같은 디렉터리에서 하나의 기능 또는 정책 변경을 구성하는 경우
- 변경 파일 수가 많아 단락 단위 분류가 커밋 이해도를 낮추는 경우
- `00-governance/`, `01-planning/`, `03-development/`처럼 단계 또는 산출물 경계가 커밋 의도를 더 명확히 설명하는 경우
- Junction 또는 미러 경로가 동일 내용을 중복 표시하는 경우

### 4.3 파일 상태별 처리

| 상태 | 처리 기준 |
| --- | --- |
| 수정(`M`) | `git diff <path>`를 확인하고 단락 또는 디렉터리 기준으로 분류한다. |
| 신규(`??`) | 파일 목적과 위치를 확인한 뒤 `git add <path>`로 스테이징한다. |
| 삭제(`D`) | `git rm`을 사용하지 않고 `git add -u <path>`로 삭제 상태를 스테이징한다. |
| 이름 변경(`R`) | rename 상태와 내용 변경을 함께 확인하고, 목적이 다르면 분리한다 (auto mode 의 분류 단계에서 처리). |

## 5. 절차

### 5.1 변경 상태 수집

1. `git status --porcelain`으로 변경 파일과 상태를 확인한다.
2. 변경이 없으면 "커밋할 변경 없음"으로 종료한다.
3. 삭제 파일이 있으면 `git rm`을 사용하지 않는다는 원칙을 다시 확인한다.

### 5.2 변경 내용 분석

1. 수정 파일은 `git diff <path>`로 변경 단락을 확인한다.
2. 신규 파일은 전체 내용을 읽고 목적, 문서 유형, 경로를 확인한다.
3. 삭제 파일은 삭제 목적과 영향 범위를 확인한다.
4. 변경을 기본 단락 단위로 묶되, 규모가 크거나 별도 구분이 필요하면 디렉터리 단위로 재분류한다.

### 5.3 그룹 분류 보고

각 그룹에 대해 다음 정보를 작업 로그에 기록한다.

- 그룹 번호
- 포함 파일
- 분류 기준: 단락 단위 또는 디렉터리 단위
- Conventional Commits 메시지 초안
- 삭제 파일이 포함된 경우 `git add -u`로 처리한다는 안내

auto mode 에서는 §5.4 / §5.5 로 즉시 진행한다. 분류나 메시지 자체에 모호함이 있어 작업자가 명시적으로 요청한 경우에만 사용자 확인을 거친다.

### 5.4 스테이징

그룹별로 필요한 변경만 스테이징한다.

- 전체 파일을 포함하는 신규 또는 단순 변경: `git add <path>`
- 수정 파일 일부만 포함: `git add -p <path>` 또는 `git apply --cached` 기반 부분 스테이징
- 삭제 파일 포함: `git add -u <path>`
- 여러 삭제 파일을 같은 그룹으로 묶는 경우: 각 경로에 대해 `git add -u <path>`를 사용하거나, 그룹 전체가 삭제 반영만 포함될 때 `git add -u`를 사용

스테이징 후 `git diff --cached --stat`으로 의도한 파일만 포함됐는지 확인한다.

### 5.5 커밋

1. 분류된 그룹은 auto mode 로 즉시 커밋한다 (사용자 확인 단계 없음).
2. 메시지는 `git commit -m "<subject>" -m "<body>"` 형식으로 작성한다.
3. 커밋 후 `git log -1 --stat`으로 포함 파일을 확인한다.
4. 다음 그룹으로 진행한다.

## 6. Conventional Commits 메시지 기준

메시지 형식은 다음을 따른다.

```text
<type>[optional scope]: <subject>

[optional body]
```

### 6.1 type 기준

| 변경 성격 | type |
| --- | --- |
| 신규 기능, 신규 문서 산출물 | `feat` |
| 문서 본문, 링크, 설명 수정 | `docs` |
| 오류 수정, 잘못된 내용 정정 | `fix` |
| 구조 정리, 분류 방식 개선 | `refactor` |
| 메타데이터, 설정, 관리성 변경 | `chore` |
| 테스트 문서 또는 테스트 코드 | `test` |

### 6.2 scope 기준

- `00-governance/skills/...`: `skills`
- `00-governance/reviews/...`: `reviews`
- `01-planning/charter/...`: `charter`
- `01-planning/requirements/...`: `requirements`
- `03-development/...`: `development`
- 여러 영역을 포함하면 가장 상위 의도에 맞는 scope를 사용하거나 scope를 생략한다.

### 6.3 subject 기준

- 첫 글자는 Conventional Commits 관례에 맞춰 소문자 영문 또는 자연스러운 한국어 동사구로 시작한다.
- 마침표를 붙이지 않는다.
- 50자 이내를 권장한다.
- 예: `docs(skills): clarify commit grouping rules`

## 7. 충돌 및 예외 처리

- 분류 기준이 모호하면 §4 의 단락 단위 / 디렉터리 단위 규칙을 적용해 자체 판단한다 (auto mode). 판단 근거는 작업 로그에 기록한다.
- 부분 스테이징 결과가 의도와 다르면 `git restore --staged <path>`로 되돌린 뒤 다시 스테이징한다.
- 삭제 파일을 발견했을 때 `git rm`을 실행하지 않는다.
- 삭제 파일이 이미 `git rm`으로 스테이징된 경우, 현재 상태를 작업 로그에 보고하고 `git restore --staged <path>` 후 `git add -u` 기준으로 다시 처리한다.
- Junction 또는 미러 경로가 동일 변경을 중복 표시하면 동일 inode 여부를 확인하고 하나의 변경 그룹으로 취급한다.

## 8. 종료 조건

- 모든 변경 파일이 의도한 그룹 중 하나에 포함된다.
- 각 그룹은 auto mode 로 커밋된다.
- `git status`가 깨끗하거나, 남은 변경이 의도적으로 보류된 상태임을 작업 로그에 기록한다.
- 생성된 커밋 목록과 남은 변경 여부를 최종 보고한다.

## 9. 변경 이력

| 버전 | 일자 | 작성자 | 변경 요약 |
| --- | --- | --- | --- |
| v0.2 | 2026-07-23 | MONINGSUN | Auto mode 도입. §2.1 의 정보 조회·스테이징·커밋 카테고리(★)는 사용자 확인 없이 즉시 실행. §5.3 사용자 확인 단계 제거 (그룹 분류 보고로 변경), §5.5 커밋 절차 단순화, §7 분류 모호함 자체 판단, §8 종료 조건에서 사용자 보고 표현 정리. |
| v0.1 | 2026-07-20 | MONINGSUN | 초안 작성. git 변경 이력 분류, 부분 스테이징, Conventional Commits 커밋 기준 정의. |
| v0.1 | 2026-07-20 | MONINGSUN | 삭제 파일은 `git rm` 대신 `git add -u`로 처리하도록 명시. UTF-8 사용 원칙과 단락 기본/디렉터리 예외 분류 기준 추가. |

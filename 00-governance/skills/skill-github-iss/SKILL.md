---
name: skill-github-iss
description: GitHub MCP 도구로 Issue 및 PR 생명주기 관리 — issue 목록·조회·생성·수정·댓글, PR 목록·생성·리뷰·병합, 라벨 관리
---

# GitHub Issue & PR Management — Governance Skill SPEC

## 메타

- **상태**: Decided
- **버전**: v0.1
- **작성일**: 2026-08-18
- **최종갱신일**: 2026-08-18
- **책임자**: MONINGSUN
- **결정권자**: MONINGSUN
- **단계(phase)**: gov (거버넌스 산출물)
- **역할(role)**: github-manager
- **대상 Repository**: `MONINGSUN/study-ai-harness` (`owner=MONINGSUN`, `repo=study-ai-harness`)

## 1. 목적

본 skill은 GitHub MCP 도구를 통해 **Issue**와 **Pull Request**의 전체 생명주기를 관리한다.

1. **Issue 관리** — 생성, 목록 조회, 검색, 개별 조회, 수정, 댓글, 라벨 조작
2. **PR 관리** — 생성(템플릿 자동 탐색), 목록 조회, 읽기(diff/files/commits/reviews/check_runs/status), 리뷰(pending review → line comment → submit), 병합(squash 권장)
3. **구조화된 출력** — 모든 작업 결과를 status/id_or_number/artifact_url/summary 형식으로 보고

본 skill은 기존 스킬/에이전트(`skill-gov-commit-classify`, `coder-agent`, `strict-reviewer`)와 연동하지 않는다. 독립적으로 동작한다.

## 2. 범위

### 2.1 포함 (In Scope)

- **Issue**
  - 목록 조회: `list_issues` — state/labels 필터, orderBy, perPage
  - 검색: `search_issues` — 키워드, Assignee, Label, 날짜 복합 쿼리
  - 개별 조회: `issue_read`(get / get_comments / get_labels / get_sub_issues / get_parent)
  - 생성: `issue_write`(method: create) — title, body, labels, assignees, milestone, type
  - 수정: `issue_write`(method: update) — title, body, state, labels, state_reason
  - 댓글: `add_issue_comment` — 본문 + reaction(선택)
- **Pull Request**
  - 목록 조회: `list_pull_requests` — state/base/head 필터
  - 검색: `search_pull_requests` — 복합 쿼리
  - 생성: `create_pull_request` — 템플릿 탐색(`get_file_contents`) 후 적용
  - 읽기: `pull_request_read`(get / get_diff / get_files / get_commits / get_reviews / get_check_runs / get_status / get_comments)
  - 리뷰: `pull_request_review_write`(create → pending review), `add_comment_to_pending_review`(라인별 코멘트), `submit_pending`(APPROVE/REQUEST_CHANGES/COMMENT)
  - 스레드 처리: `pull_request_review_write`(resolve_thread / unresolve_thread)
  - 병합: `merge_pull_request` — squash 권장
  - Copilot 검토: `request_copilot_review`
- **기타**
  - 인증 컨텍스트: `get_me`
  - 라벨 조회: `get_label`
  - 이슈 타입 확인: `list_issue_types`

### 2.2 제외 (Out of Scope)

- Branch 생성/관리 (`create_branch`, `list_branches`)
- Commit 조회 (`list_commits`, `get_commit`)
- Code 검색 (`search_code`)
- Release/Tag (`list_releases`, `get_tag` 등)
- Team/Collaborator (`get_teams`, `list_repository_collaborators`)
- 파일 직접 쓰기 (`create_or_update_file`, `delete_file`, `push_files`)
- Fork (`fork_repository`)
- Secret scanning (`run_secret_scanning`)
- 웹훅 설정 (`webhook`)
- Copilot chat (`copilot_chat`)

## 3. 트리거

본 skill이 활성화되는 조건:

1. **명시적 사용자 요청**: "issue 목록 보여줘", "PR 리뷰해줘", "이슈 생성해줘" 등의 GitHub 관련 요청 키워드 감지
2. **직접 호출**: `/skill skill-github-iss` 슬래시 명령어

## 4. 입력 계약

본 skill은 다음을 **호출자가 전달**하는 것을 전제로 한다. self-driven 입력 수집은 하지 않음.

| 파라미터 | 타입 | 필수 | 설명 |
|----------|------|------|------|
| `owner` | string | Yes | GitHub organization 또는 username |
| `repo` | string | Yes | Repository 이름 |
| `operation` | enum | Yes | `issue-list` / `issue-search` / `issue-get` / `issue-create` / `issue-update` / `pr-list` / `pr-search` / `pr-create` / `pr-read` / `pr-review` / `pr-merge` / `comment-add` / `label-get` |
| `issue_number` | integer | Conditional | 대상 Issue 번호 (개별 조회/수정/댓글 시) |
| `pr_number` | integer | Conditional | 대상 PR 번호 (PR 읽기/리뷰/병합 시) |
| `title` | string | Conditional | 생성 시 제목 |
| `body` | string | Conditional | 생성/수정 시 본문 |
| `state` | enum | Conditional | `open` / `closed` |
| `labels` | string[] | Optional | 라벨 목록 |
| `assignees` | string[] | Optional | Assignee 목록 |
| `milestone` | integer | Optional | Milestone 번호 |
| `type` | string | Optional | Issue 타입 (`list_issue_types` 참조) |
| `review_event` | enum | Optional | `APPROVE` / `REQUEST_CHANGES` / `COMMENT` |
| `merge_method` | enum | Optional | `merge` / `squash` / `rebase` (기본값: `squash`) |
| `query` | string | Conditional | 검색 쿼리 (`search_issues`, `search_pull_requests`) |
| `reaction` | enum | Optional | 반응 이모지: `+1`, `-1`, `laugh`, `confused`, `heart`, `hooray`, `rocket`, `eyes` |
| `page` | integer | Optional | 페이지 번호 (기본값: 1) |
| `perPage` | integer | Optional | 페이지 크기 (기본값: 30, 최대: 100) |
| `ownerOrRepo` | string | Optional | `owner` 또는 `repo` 중 누락된 쪽 (예: owner만 주어지면 repo가 없으면 study-ai-harness 사용) |

## 5. 사전 조건

다음 사항을 먼저 확인한다.

1. **인증 확인**: 반드시 `mcp__github__get_me`를 첫 호출하여 현재 사용자 인증 상태와 권한 확인
2. **Repository 가용성**: `owner` + `repo` 조합으로 유효한 리포지토리인지 간접 확인 (도구 실행 시 404 등으로 검증 가능)
3. **인코딩**: UTF-8 기준

## 6. 기능 상세 — MCP Tool Mapping

### 6.1 Issue Operations

| Capability | MCP Tool | 주요 파라미터 |
|------------|----------|---------------|
| Issue 목록 | `mcp__github__list_issues` | owner, repo, state, labels, orderBy, direction, page, perPage, fields |
| Issue 검색 | `mcp__github__search_issues` | query (필터링된 자연어), owner, repo, sort, order, page, perPage, fields |
| Issue 개별 조회 | `mcp__github__issue_read`(method: get) | method, owner, repo, issue_number |
| Issue — 댓글 조회 | `mcp__github__issue_read`(method: get_comments) | method, owner, repo, issue_number |
| Issue — 라벨 조회 | `mcp__github__issue_read`(method: get_labels) | method, owner, repo, issue_number |
| Issue — 하위 이슈 | `mcp__github__issue_read`(method: get_sub_issues) | method, owner, repo, issue_number |
| Issue — 부모 이슈 | `mcp__github__issue_read`(method: get_parent) | method, owner, repo, issue_number |
| Issue 생성 | `mcp__github__issue_write`(method: create) | method, owner, repo, title, body, labels, assignees, milestone, type |
| Issue 수정 | `mcp__github__issue_write`(method: update) | method, owner, repo, issue_number, title, body, state, state_reason, labels, assignees |
| Issue — 댓글 추가 | `mcp__github__add_issue_comment` | owner, repo, issue_number, body, reaction |
| Issue — 댓글_reaction | `mcp__github__add_issue_comment` | owner, repo, issue_number, comment_id, reaction |

### 6.2 Pull Request Operations

| Capability | MCP Tool | 주요 파라미터 |
|------------|----------|---------------|
| PR 목록 | `mcp__github__list_pull_requests` | owner, repo, state, base, head, sort, direction, fields, page, perPage |
| PR 검색 | `mcp__github__search_pull_requests` | query, owner, repo, sort, order, page, perPage, fields |
| PR 생성 | `mcp__github__create_pull_request` | owner, repo, title, head, base, body, draft, reviewers |
| PR 읽기 (기본) | `mcp__github__pull_request_read`(method: get) | method, owner, repo, pullNumber |
| PR 읽기 (diff) | `mcp__github__pull_request_read`(method: get_diff) | method, owner, repo, pullNumber |
| PR 읽기 (파일) | `mcp__github__pull_request_read`(method: get_files) | method, owner, repo, pullNumber, page, perPage |
| PR 읽기 (커밋) | `mcp__github__pull_request_read`(method: get_commits) | method, owner, repo, pullNumber, page, perPage |
| PR 읽기 (리뷰) | `mcp__github__pull_request_read`(method: get_reviews) | method, owner, repo, pullNumber, page, perPage |
| PR 읽기 (체크) | `mcp__github__pull_request_read`(method: get_check_runs) | method, owner, repo, pullNumber |
| PR 읽기 (상태) | `mcp__github__pull_request_read`(method: get_status) | method, owner, repo, pullNumber |
| PR 읽기 (코멘트) | `mcp__github__pull_request_read`(method: get_comments) | method, owner, repo, pullNumber, page, perPage |
| PR 리뷰 (생성) | `mcp__github__pull_request_review_write`(method: create) | method, owner, repo, pullNumber, body, event, commitID |
| PR 리뷰 (라인 코멘트) | `mcp__github__add_comment_to_pending_review` | owner, repo, pullNumber, path, body, subjectType, line, side |
| PR 리뷰 (제출) | `mcp__github__pull_request_review_write`(method: submit_pending) | method, owner, repo, pullNumber, body, event |
| PR 리뷰 (스레드 해결) | `mcp__github__pull_request_review_write`(method: resolve_thread) | method, threadId |
| PR 리뷰 (스레드 해제) | `mcp__github__pull_request_review_write`(method: unresolve_thread) | method, threadId |
| PR 업데이트 | `mcp__github__update_pull_request` | method, owner, repo, pullNumber, title, body, state, reviewers |
| PR 병합 | `mcp__github__merge_pull_request` | owner, repo, pullNumber, merge_method, commit_title, commit_message |
| PR — Copilot 검토 | `mcp__github__request_copilot_review` | owner, repo, pullNumber |

### 6.3 기타 Operations

| Capability | MCP Tool | 주요 파라미터 |
|------------|----------|---------------|
| 인증 컨텍스트 | `mcp__github__get_me` | (없음) |
| 라벨 조회 | `mcp__github__get_label` | owner, repo, name |
| 이슈 타입 확인 | `mcp__github__list_issue_types` | owner, repo |
| PR — 댓글 답글 | `mcp__github__add_reply_to_pull_request_comment` | owner, repo, commentId, body, reaction |
| PR — 브랜치 업데이트 | `mcp__github__update_pull_request_branch` | owner, repo, pullNumber, expectedHeadSha |

## 7. 절차

각 워크플로우는 `owner` + `repo`를 기본 파라미터로 받는다.

### A: Issue 목록 조회

1. `mcp__github__list_issues` 호출 — state(옵션), labels(옵션), orderBy(기본: CREATED_AT, DESC), perPage(30~100)
2. 결과가 없으면 empty list 반환
3. 구조화된 결과输出 (섹션 8 준수)

### B: Issue 검색

1. `mcp__github__search_issues` 호출 — query 자연어 필터 (예: `"is:open label:bug assignee:MONINGSUN"`)
2. MCP 지침: `sort`와 `order`는 별도 파라미터로 전달, query 문자열 내에는 포함 금지
3. pagination 적용 (5~10건 배치)
4. 결과 포맷팅

### C: Issue 개별 조회

1. `mcp__github__issue_read`(method: get) 호출 — 핵심 정보 획득
2. 필요시 하위 호출:
   - `get_comments` — 댓글 전체
   - `get_labels` —assigned 라벨
   - `get_sub_issues` — 자식 이슈
   - `get_parent` — 부모 이슈
3. 단일 결과로서 구조화 output

### D: Issue 생성

1. `mcp__github__list_issue_types`(owner, repo) — Organization에서 사용하는 경우 issue type 확인
2. `mcp__github__search_issues` — 중복 체크 (optional, 선행)
3. `mcp__github__issue_write`(method: create) — title, body, labels, assignees, milestone, type 전달
4. 생성 성공 시 `issue_read`(method: get)으로 검증 (선택사항)
5. output

### E: Issue 수정

1. `mcp__github__issue_read`(method: get) — 현재 상태 확인 (선택)
2. `mcp__github__issue_write`(method: update) — 변경 필드만 전달 (title, body, state, state_reason, labels, assignees)
3. `state_reason` 필수: state를 closed로 변경 시 반드시 `completed`, `not_planned`, `duplicate` 중 하나 지정
4. output

### F: PR 목록 조회

1. `mcp__github__list_pull_requests` 호출 — state(open/closed/all), base(옵션), head(옵션)
2. pagination 처리
3. output

### G: PR 생성

1. PR 템플릿 탐색: `mcp__github__get_file_contents` — 경로:
   - `PULL_REQUEST_TEMPLATE.md` (루트)
   - `.github/PULL_REQUEST_TEMPLATE.md` (표준 위치)
2. 템플릿 존재 시 내용을 PR body에 활용
3. `mcp__github__create_pull_request` — title, head branch, base branch, body (템플릿 기반)
4. `reviewers`(선택) — 특정 reviewer 요청 시 `update_pull_request` 으로 추가

### H: PR 리뷰

1. `mcp__github__pull_request_read`(method: get) — PR 기본 정보 획득
2. `mcp__github__pull_request_read`(method: get_files) — 변경 파일 목록
3. 필요시 `get_diff`, `get_commits`, `get_check_runs`, `get_status` 추가로 컨텍스트 확보
4. 코드 분석 수행 (내부 판단 또는 외부 agent 위임 — 외부 연동 없음)
5. **리뷰 작성 (MCP 권장 순서 준수)**:
   a. `mcp__github__pull_request_review_write`(method: create) — body, commitID 로 pending review 생성
   b. `mcp__github__add_comment_to_pending_review` — 라인별 코멘트 추가 (path, line, body, subjectType)
   c. `mcp__github__pull_request_review_write`(method: submit_pending) — event(APPROVE/REQUEST_CHANGES/COMMENT) 로 제출
6. output

### I: Pre-Merge 체크

1. `mcp__github__pull_request_read`(method: get_check_runs) — CI 체크 결과
2. `mcp__github__pull_request_read`(method: get_status) — combined commit status
3. 모든 필수 체크가 통과해야 병합 진행; 실패하면 보고 후 대기
4. output (통과/대기)

### J: PR 병합

1. (I 단계 필수) — Pre-Merge 체크 완료 확인
2. `mcp__github__merge_pull_request` — merge_method(기본 `squash`), commit_title, commit_message
3. `mcp__github__pull_request_read`(method: get) — 병합 상태 확인
4. output

### K: 댓글/라벨

1. **Issue 댓글**: `mcp__github__add_issue_comment` — issue_number, body(또는 reaction)
2. **PR 답글**: `mcp__github__add_reply_to_pull_request_comment` — commentId, body
3. **라벨 조회**: `mcp__github__get_label` — label name, owner, repo
4. output

## 8. 출력 형식

모든 작업 결과는 다음 구조로 보고한다.

```
[STATUS] {SUCCESS | FAILED | BLOCKED}
ID: {issue_number 또는 pr_number}
URL: {GitHub URL (https://github.com/{owner}/{repo}/issues/{N} 또는 .../pull/{N})}
SUMMARY: {한 줄 요약}
```

**Issue 목록/검색 시:**

```
[STATUS] SUCCESS
COUNT: {결과 수}
RESULTS:
  - #{issue_number}: {title} — {state}, Assignee: {username}, Labels: [{labels}]
    URL: {url}
  - ...
```

**PR 리뷰 시:**

```
[STATUS] {APPROVED | CHANGES_REQUESTED | COMMENT_ONLY}
PR: #{pr_number}
REVIEWS:
  - Finding #1: {Severity} — {Description} (@{file}:{line})
  - ...
RECOMMENDATION: {Approve | Request Changes | Comment Only}
```

## 9. 종료 조건 / 통과 기준

- 모든 MCP 도구 호출이 성공적으로 완료되거나 예상된 에러로 BLOCKED
- output 형식이 규칙 (§8) 을 따름
- Issue 목록/검색: pagination 처리 완료 (전체 결과 수 대비 명시)
- Issue 생성: 실제 Issue 번호 할당됨
- Issue 수정: `state_reason` 누락 없이 전달됨
- PR 생성: 템플릿 반영 확인, branch/base 조합 유효
- PR 리뷰: pending review → submit 순서 유지
- PR 병합: Pre-Merge 체크 통과 후 실행

## 10. 에러 처리 및 제한사항

| 에러 유형 | 처리 방식 |
|-----------|-----------|
| 인증 실패 (`get_me` 실패) | BLOCKED, MCP 연결 재확인 안내 |
| Rate Limit (MCP 응답 403/429) | BLOCKED, 백오프 후 재시도 또는 사용자에게 알림 |
| 중복 Issue (`search_issues` 유사 제목 매칭) | 경고 후 생성 진행 여부 확인 요청 |
| 없는 Issue/PR 번호 (404) | BLOCKED, 값 검증 안내 |
| 권한 부족 (write Forbidden) | BLOCKED, repository 접근 권한 확인 안내 |
| `state_reason` 누락 (Issue close 시) | BLOCKED, `completed`/`not_planned`/`duplicate` 선택 요청 |
| Invalid label | BLOCKED, 유효한 label 목록 조회 후 재입력 요청 |
| Template not found | 경고 후 기본 body로 진행 (blocking 아님) |

## 11. 주의사항

- 기존 구성(`skill-gov-commit-classify`, `coder-agent`, `strict-reviewer`, `feature-test`)과 연동하지 않는다.
- branch/create_branch, commit/list_commits, code/search_code, release, team/collaborator 외부는 비범위다.
- `get_file_contents` 및 `push_files` 등은 PR 생성 시 템플릿 탐색용으로만 사용하며, 파일 직접 편집 목적로는 사용하지 않는다.
- 모든 출력은 UTF-8 기준이다.

## 12. 변경 이력

| 버전 | 일자 | 작성자 | 변경 요약 |
| --- | --- | --- | --- |
| v0.1 | 2026-08-18 | MONINGSUN | 초안 작성 — Issue 목록·조회·생성·수정·댓글, PR 목록·생성·리뷰·병합, Label/Copilot 포함. 기존 구성과 비연동 명시. branch/commit/code search/release/tag 제외한 17개 tool group 정의. |

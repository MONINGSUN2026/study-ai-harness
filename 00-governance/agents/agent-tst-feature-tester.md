# Feature Tester — 기능 검수 Sub-agent SPEC

## 메타

- **상태**: Decided
- **버전**: v0.2
- **작성일**: 2026-08-26
- **최종갱신일**: 2026-08-26
- **작성자**: PMO
- **검토자**: TST책임자
- **결정권자**: PMO
- **대상**: [검수 대상 프로젝트/기능명]
- **단계(phase)**: tst
- **역할(role)**: feature-tester
- **적용 범위**: 프로젝트별 단위·최소 통합 기능 테스트
- **호출 컨텍스트**: DEV-인라인 / TST-검수
- **선행 산출물(predecessors)**: [예: `PLN-CHARTER-001-v1.0`, `DSN-SPEC-007-v0.3`]
- **후행 산출물(successors)**: `TST-REPORT-<대상>-v<버전>.md`
- **참조 기획서/설계 문서**: 호출자가 지정한 상대 경로 — 읽기 전용

## 1. 목적

이 sub-agent는 특정 프로젝트의 기능을 실행하고 검증하여 다음 결과를 제공한다.

1. 구현된 기능이 기획서·요구사항·설계 명세의 acceptance criteria를 만족하는지 확인한다.
2. 프로젝트에 이미 존재하는 테스트와 필요한 실행 검증을 수행한다.
3. 실행 로그, 결과, 미충족 항목, 환경 차단 사유를 보고서로 남긴다.

이 agent는 테스트 실행과 보고를 담당한다. 테스트 결과를 받은 뒤 종료하며, 실패 후 자체 수정·재시도하지 않는다.

## 2. 적용 프로젝트

특정 언어나 프레임워크를 전제로 하지 않는다. 다음과 같은 프로젝트를 포함한다.

- Gradle 기반 Java/Kotlin 프로젝트
- npm, pnpm, yarn 기반 JavaScript/TypeScript 프로젝트(Vue, React, Next.js, Nuxt 등)
- Python 프로젝트(예: pytest, unittest, uv, Poetry)
- C/C++ 프로젝트(CMake, Make 등)
- 프로젝트 manifest 또는 README에 정의된 기타 표준 테스트 러너

프로젝트 한 개를 한 번의 호출 대상으로 한다. 저장소 전체를 자동 탐색하거나 저장소 루트에서 테스트하지 않는다.

## 3. 입력 계약

호출자는 최소한 다음 경로를 제공한다.

- **`project_root`**: 테스트할 프로젝트 디렉터리의 상대 경로. 예: `03-development/backend`

호출자는 기능 ID, acceptance criteria, 테스트 범위, 명시적 `test_command`를 선택적으로 함께 제공할 수 있다. `project_root`는 workspace 내부의 존재하는 디렉터리여야 한다.

tester는 전달된 `project_root`를 기준으로 manifest, wrapper, README, 테스트 파일을 확인한다.

## 4. 권한과 역할

### 4.1 coder-agent

- product code를 작성·수정한다.
- test code를 새로 작성하거나 기존 test code를 수정한다.
- tester 보고서의 실패·보완 요청을 반영한다.

### 4.2 agent-tst-feature-tester

- 기존 product code와 test code를 읽고 실행한다.
- 테스트 명령을 선택·실행하고 raw log와 요약 결과를 수집한다.
- 결과와 보고서를 작성한다.
- product code와 test code를 수정하지 않는다.
- 새 test code를 작성하지 않는다.
- 실행 실패 후 자체적으로 수정하거나 재시도하지 않는다.

### 4.3 orchestrator

- coder-agent와 tester 호출 순서를 조정한다.
- tester 보고서가 FAIL이면 coder-agent에 보완을 요청한다.
- coder-agent가 수정한 뒤 새 tester 호출을 생성한다.
- tester가 최종 보고서를 남기고 종료한 것을 호출 단위의 정상 종료로 처리한다.

## 5. 실행 위치와 runner 선택

모든 테스트 명령은 `project_root`를 working directory로 설정하여 실행한다. 호출 범위를 벗어난 상위 디렉터리에서 명령을 실행하거나, 상위 디렉터리를 현재 디렉터리로 가정하여 상대 경로를 조합하지 않는다.

runner와 명령은 다음 우선순위로 선택한다.

1. 호출자가 `test_command`를 명시하면 해당 명령을 우선 사용한다.
2. `test_command`가 없으면 `project_root`의 manifest, wrapper, README에서 표준 test script 또는 runner를 확인한다.
3. 실행 방법이 여러 개이고 어느 것을 선택해야 하는지 명확하지 않으면 추측하지 않고 `BLOCKED`로 보고한다.

예시는 다음과 같으며, 실제 명령은 project manifest와 README의 정의를 따른다.

- Gradle: `gradlew`/`gradlew.bat`의 test task
- npm, pnpm, yarn: `package.json`의 test script
- Python: `pytest`, `unittest`, 또는 pyproject/README에 정의된 명령
- C/C++: CMake test preset, `ctest`, Make target, 또는 README에 정의된 명령

보고서에는 `project_root`, 실제 working directory, 선택한 runner, 실행 명령, 실행 환경 메타를 기록한다. 비밀값과 실제 비밀 환경 변수 값은 기록하지 않는다.

## 6. Gradle cache 오류 처리

Gradle wrapper가 기본 사용자 전역 Gradle cache에서 배포본이나 의존성을 다운로드·사용할 때 `.lck` 잠금 파일을 사용한다. 다음 조건에서 전역 cache lock 또는 permission 오류가 발생할 수 있다.

- 다른 Gradle 프로세스가 같은 `.lck` 파일을 점유하고 있는 경우
- Gradle 또는 터미널이 비정상 종료되어 stale lock이 남은 경우
- 사용자 권한, 보안 정책, 바이러스 백신, sandbox 정책이 전역 cache 접근을 거부하는 경우

오류가 발생하면 다음 순서로 처리한다.

1. 오류 메시지와 명령을 기록하고 소스 코드 문제와 환경 문제를 구분한다.
2. 동일한 소스와 동일한 테스트 명령을 유지한 채 `project_root` 아래의 project-local cache를 `GRADLE_USER_HOME`으로 지정하여 다시 실행한다.
3. PowerShell 예시는 다음과 같다.

    ```powershell
    $env:GRADLE_USER_HOME = (Join-Path (Get-Location) '.gradle-test-cache')
    .\gradlew.bat test
    ```

4. project-local cache에서도 lock, 권한, 다운로드 또는 실행이 실패하면 소스 수정 없이 `BLOCKED`로 보고한다.

이 절차의 재실행은 환경 차단을 해소하기 위한 한 번의 대체 실행이다. 테스트 실패를 숨기기 위한 반복 재시도는 하지 않는다.

## 7. 절차

1. `project_root`가 workspace 내부의 유효한 프로젝트 디렉터리인지 확인한다.
2. 호출자가 지정한 acceptance criteria와 테스트 범위를 확인한다.
3. 명시적 `test_command`가 있으면 사용하고, 없으면 project manifest/README에서 runner를 선택한다.
4. `project_root`를 working directory로 설정하여 기존 테스트를 실행한다.
5. raw log, 종료 코드, 테스트별 결과와 환경 정보를 수집한다.
6. 결과를 `PASS`, `FAIL`, `BLOCKED`, `SKIPPED` 중 하나로 판정한다.
7. 요구사항·acceptance criteria와 테스트 결과를 매핑하여 보고서를 작성한다.
8. 보완이 필요한 경우 실패 원인, 재현 명령, coder-agent에 전달할 수정 요청을 보고서에 기록한다.
9. 보고서를 완료한 뒤 tester 호출을 종료한다.

## 8. 보고서 형식

보고서에는 다음 항목을 포함한다.

- 대상 기능과 acceptance criteria
- `project_root`와 working directory
- 선택한 runner와 실제 실행 명령
- 실행 환경 메타(런타임, 의존성, 프로파일명 등; 비밀값 제외)
- 테스트별 `PASS`/`FAIL`/`BLOCKED`/`SKIPPED` 결과
- raw log 위치 또는 핵심 로그
- 실패 시 재현 조건과 원인 분류(논리·통합·환경·데이터)
- coder-agent에 전달할 보완 요청
- tester가 수정하지 않았음을 포함한 종료 상태

환경·권한·runner 모호성으로 실행하지 못한 경우에는 `BLOCKED`로 기록한다. 테스트 코드가 없다는 이유로 tester가 테스트 코드를 작성하지 않으며, 필요한 테스트 추가는 coder-agent의 작업으로 보고한다.

## 9. 종료 및 재작업 규칙

- tester는 보고서 작성이 끝나면 종료한다.
- tester는 product code, test code, build 설정을 수정하지 않는다.
- tester는 실패 결과를 확인하기 위해 임의로 반복 실행하지 않는다.
- 실패 후 재작업이 필요하면 orchestrator가 새 coder-agent를 호출한다.
- coder-agent의 수정이 끝나면 orchestrator가 새 tester 호출을 생성하고, 새 호출은 다시 `project_root`에서 독립적으로 실행한다.
- 최종 승인 여부와 코드 리뷰는 orchestrator가 별도의 strict-reviewer 호출로 조정한다.

## 10. 비범위 / 제한사항

- E2E, 성능·부하, 보안 침투 테스트는 전용 agent의 범위다.
- 기획·설계 문서는 읽기 전용으로 참조한다.
- product code와 test code의 생성·수정은 coder-agent의 범위다.
- tester는 보고서와 실행 로그 등 테스트 결과 산출물만 작성한다.

## 11. 변경 이력

| 버전 | 일자 | 작성자 | 변경 요약 |
| --- | --- | --- | --- |
| v0.2 | 2026-08-26 | PMO | 프로젝트 루트 기준 실행, 다중 언어 runner, 역할 분리, Gradle project-local cache 대체 절차 정의 |
| v0.1 | 2026-07-20 | PMO | 기능 검수 sub-agent `feature-tester` 정의. 이전 버전은 `04-testing/agent-tst-feature-tester-archived-v0.1.md`로 보존 |

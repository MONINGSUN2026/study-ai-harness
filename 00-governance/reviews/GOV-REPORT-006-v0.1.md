# 2026-07-21 개발 설계 인프라 결정 기록

## 메타
- **상태**: Decided
- **버전**: v0.1
- **일자**: 2026-07-21
- **책임자**: MONINGSUN
- **결정권자**: MONINGSUN
- **원문 증빙**: `2026-07-21_3_개발설계_회의록.txt`

## 1. 결정 사항
- local 및 내부망 실행 환경은 Docker Compose를 사용한다.
- PostgreSQL은 host port `8000`을 사용하고 container 내부 port는 `5432`를 사용한다.
- backend API는 port `8011`을 사용한다.
- frontend는 port `8012`를 사용한다.
- database name은 `TEST_BOARD`를 사용한다.
- DB 역할은 DBA 역할과 application 전용 역할을 분리한다.
- 공식 문서에는 DB 계정명과 비밀번호를 기록하지 않고 환경변수명만 정의한다.
- DB 객체 naming은 UPPER_SNAKE_CASE를 사용한다.
- PK/FK key column은 `<TABLE_NAME>_KEY` 형식을 사용한다.
- 변수명은 의미가 즉시 드러나게 작성하되 불필요하게 긴 이름은 피한다.

## 2. 배경
개발 설계 회의에서 backend, frontend, database의 local 실행 포트와 Docker Compose 기반 구성 방향을 확정했다. 계정 정보는 원문 증빙에만 보존하고, 공식 산출물은 보안 기준에 맞춰 환경변수명 중심으로 관리한다.

## 3. 적용 범위
- 인프라 설계
- 배포 계획
- 개발 인프라 작업 계획
- database 설계
- 코드 컨벤션

## 4. 영향받는 문서
- `../../05-deployment/environments/DEP-SPEC-001-v0.1.md`
- `../../05-deployment/DEP-PLAN-001-v0.2.md`
- `../../03-development/infrastructure/DEV-PLAN-001-v0.1.md`
- `../../02-design/database/DSN-SPEC-001-v0.2.md`
- `../../03-development/DEV-SPEC-002-v0.3.md`

## 5. 후속 조치
- 인프라 설계는 DEP-SPEC-001 v0.2로 갱신한다.
- 배포 계획은 DEP-PLAN-001 v0.3로 갱신한다.
- 개발 인프라 계획은 DEV-PLAN-001 v0.2로 갱신한다.
- database 설계와 코드 컨벤션은 DB naming 규칙을 반영해 갱신한다.
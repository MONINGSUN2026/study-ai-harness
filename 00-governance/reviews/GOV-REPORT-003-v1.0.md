# 2026-07-20 기획 회의 결정 기록

## 메타
- **상태**: Decided
- **버전**: v1.0
- **일자**: 2026-07-20
- **책임자**: MONINGSUN
- **결정권자**: MONINGSUN
- **원문 증빙**: `2026-07-20_회의록.txt`

## 1. 결정 사항
- 1차 MVP 범위는 게시글 목록/상세/작성/수정/삭제, 회원가입, 로그인, 기본 권한으로 고정한다.
- 댓글, 첨부파일, 검색, 관리자 페이지는 1차 MVP 범위에서 제외한다.
- 권한 기준은 비로그인 목록/상세 조회, 로그인 사용자 게시글 작성, 작성자 본인 수정, 관리자 삭제로 정한다.
- 기술 방향은 Java, Spring Boot, Spring Security, React, Next.js를 후보로 두고 POC 확인 후 확정한다.
- repository 전략은 기존 monorepo 결정을 유지한다. 현재 directory 구조에서 source와 docs를 분리 관리하며, 각 project 내부 README.md는 개발자 및 유지보수 편의를 위해 project 내용 중심으로 작성한다.
- 전체 일정은 2026-07-01부터 2026-07-31까지의 1차 MVP 기간으로 본다.
- 데이터 저장 방식은 User와 Post 중심으로 정하고 PostgreSQL을 사용한다.
- SQL DDL/DCL은 개발 단계에서 작성한다.
- 인증 방식은 세션 기반으로 정한다.
- 배포는 local 실행 검증 POC 이후 같은 내부망의 자체 서버에 배포하는 방향으로 정한다.

## 2. 배경
기획 회의에서는 게시판 MVP의 범위, 권한, 기술 검증, repository 운영 방식, 일정, 데이터베이스, 인증, 배포 방향을 개발 착수 전 정리했다. 일부 항목은 최종 구현 결정보다 POC와 후속 회의에서 확정할 대상으로 분리했다.

## 3. 적용 범위
- 기획 산출물의 MVP 범위, 일정, 예산, 리스크 기준
- 설계 산출물의 repository, 아키텍처, API, DB, UI 권한 기준
- 개발 단계의 SQL 작성, POC, local 검증, 내부망 배포 준비 기준

## 4. 영향받는 문서
- `../../01-planning/charter/PLN-CHARTER-001-v0.1.md`
- `../../01-planning/requirements/PLN-SPEC-001-v0.1.md`
- `../../01-planning/schedule/PLN-PLAN-001-v0.1.md`
- `../../01-planning/budget/PLN-PLAN-001-v0.1.md`
- `../../01-planning/risks/PLN-REPORT-001-v0.1.md`
- `../../02-design/decisions/DSN-ADR-001-v0.1.md`
- `../../02-design/architecture/DSN-SPEC-001-v0.1.md`
- `../../02-design/api/DSN-SPEC-001-v0.1.md`
- `../../02-design/database/DSN-SPEC-001-v0.1.md`
- `../../02-design/ui-ux/DSN-SPEC-001-v0.1.md`

## 5. 후속 조치
- 영향받는 기획 및 설계 문서는 `v0.2`로 갱신한다.
- 기술 스택 최종 확정은 POC 결과 이후 별도 결정 기록으로 남긴다.
- 테스트 기준, UI 수준, 완료 기준은 다음 회의 안건으로 이관한다.
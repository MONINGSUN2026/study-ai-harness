# 개발 계획서

## 메타
- **상태**: Superseded
- **버전**: v0.2
- **작성일**: 2026-07-20
- **책임자**: MONINGSUN
- **결정권자**: MONINGSUN

## 관련 문서
- `../01-planning/charter/PLN-CHARTER-001-v0.2.md`
- `../01-planning/requirements/PLN-SPEC-001-v0.2.md`
- `../02-design/architecture/DSN-SPEC-001-v0.2.md`
- `../02-design/api/DSN-SPEC-001-v0.2.md`
- `../02-design/database/DSN-SPEC-001-v0.2.md`
- `../02-design/ui-ux/DSN-SPEC-001-v0.2.md`
- `../00-governance/reviews/GOV-REPORT-003-v1.0.md`
- `DEV-PLAN-001-v0.1.md`

## 1. 목적
2026-07-20 기획 회의 결정에 따라 개발 단계에서 따라야 할 MVP 구현 기준, POC 기준, DB/인증/권한 기준, 배포 준비 기준을 정의한다.

## 2. 개발 기준
| 항목 | 기준 |
| --- | --- |
| 기술 방향 | Java, Spring Boot, Spring Security, React, Next.js 후보를 POC 후 확정 |
| Repository | 기존 monorepo 유지, source와 docs directory 분리 |
| DB | PostgreSQL 사용 |
| SQL | DDL/DCL은 개발 단계에서 작성 |
| 인증 | 세션 기반 |
| 권한 | 비로그인 조회, 로그인 작성, 작성자 수정, 관리자 삭제 |
| 배포 | local 실행 검증 POC 이후 같은 내부망 자체 서버 배포 준비 |

## 3. 개발 범위
| ID | 범위 | 관련 요구사항 |
| --- | --- | --- |
| DEV-SCOPE-1 | 게시글 목록/상세 조회 | FR-PRD-1, FR-PRD-2 |
| DEV-SCOPE-2 | 회원가입, 로그인, 세션 인증 | FR-PRD-3, FR-PRD-4, FR-DOC-21 |
| DEV-SCOPE-3 | 로그인 사용자 게시글 작성 | FR-PRD-5 |
| DEV-SCOPE-4 | 작성자 본인 게시글 수정 | FR-PRD-6 |
| DEV-SCOPE-5 | 관리자 게시글 삭제 | FR-PRD-7 |
| DEV-SCOPE-6 | PostgreSQL 기반 User/Post 저장 구조와 SQL DDL/DCL 작성 | FR-DOC-19, FR-DOC-20 |
| DEV-SCOPE-7 | local 실행 검증 POC와 내부망 자체 서버 배포 준비 산출물 연결 | FR-DOC-22 |

## 4. 제외 범위
- 댓글, 첨부파일, 검색, 관리자 페이지 구현
- POC 전 기술 스택 최종 확정
- 외부 클라우드 또는 유료 호스팅 배포

## 5. 후속 확인
- 테스트 기준, UI 수준, 완료 기준은 `../00-governance/reviews/GOV-REPORT-004-v0.1.md`의 다음 회의 안건 결정 후 반영한다.
- POC 결과에 따라 기술 스택 확정 또는 변경 결정 기록을 작성한다.

## 6. 결정 근거
- **결정 근거**: 본 문서는 `GOV-REPORT-003-v1.0.md` 결정에 따라 `DEV-PLAN-001-v0.1.md`를 대체한다.
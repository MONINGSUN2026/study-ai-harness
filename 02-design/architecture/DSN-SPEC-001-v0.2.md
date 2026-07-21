# 시스템 아키텍처 개요

## 메타
- **상태**: Superseded
- **버전**: v0.2
- **작성일**: 2026-07-20
- **책임자**: MONINGSUN
- **결정권자**: MONINGSUN

## 관련 문서
- `../../01-planning/requirements/PLN-SPEC-001-v0.2.md`
- `../decisions/DSN-ADR-001-v0.2.md`
- `../../00-governance/reviews/GOV-REPORT-003-v1.0.md`
- `DSN-SPEC-001-v0.1.md`

## 1. 구성 원칙
| 영역 | 결정 |
| --- | --- |
| Repository | monorepo 유지, source와 docs는 directory로 분리 관리 |
| Backend | Java, Spring Boot, Spring Security 후보를 POC 후 확정 |
| Frontend | React, Next.js 후보를 POC 후 확정 |
| Database | PostgreSQL 사용 |
| Auth | 세션 기반 인증 |
| Deploy | local 실행 검증 POC 이후 같은 내부망 자체 서버 배포 준비 |

## 2. 권한 기준
| 사용자 상태 | 허용 기능 |
| --- | --- |
| 비로그인 사용자 | 게시글 목록 조회, 게시글 상세 조회 |
| 로그인 사용자 | 게시글 작성 |
| 작성자 본인 | 본인 게시글 수정 |
| 관리자 | 게시글 삭제 |

## 3. 개발 인계 기준
- SQL DDL/DCL은 개발 단계에서 작성한다.
- 기술 스택 최종 확정은 POC 결과 이후 결정 기록으로 남긴다.
- 테스트 기준, UI 수준, 완료 기준은 `GOV-REPORT-004-v0.1.md`의 다음 회의 안건을 따른다.

## 4. 결정 근거
- **결정 근거**: 본 문서는 `GOV-REPORT-003-v1.0.md` 결정에 따라 `DSN-SPEC-001-v0.1.md`를 대체한다.
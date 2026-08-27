# 시스템 아키텍처 개요

## 메타
- **상태**: Decided
- **버전**: v0.3
- **작성일**: 2026-07-21
- **책임자**: MONINGSUN
- **결정권자**: MONINGSUN

## 관련 문서
- `../../01-planning/requirements/PLN-SPEC-001-v0.3.md`
- `../decisions/DSN-ADR-001-v0.2.md`
- `../ui-ux/DSN-SPEC-001-v0.3.md`
- `../../04-testing/test-plan/TST-PLAN-001-v0.1.md`
- `../../05-deployment/DEP-PLAN-001-v0.1.md`
- `../../00-governance/reviews/GOV-REPORT-004-v0.1.md`
- `DSN-SPEC-001-v0.2.md`

## 1. 구성 원칙
| 영역 | 결정 |
| --- | --- |
| Repository | monorepo 유지, source와 docs는 directory로 분리 관리 |
| Backend | Java, Spring Boot, Spring Security 후보를 POC 후 확정 |
| Frontend | React, Next.js 후보를 POC 후 확정 |
| Database | PostgreSQL 사용 |
| Auth | 세션 기반 인증 |
| UI | 기능 중심, 디자인 비용 최소화, 편의성 중심 배치 |
| Test | 자동화 테스트 포함, 운영 직전 일부 수동 QA 수행 |
| Deploy | 2026-07-31까지 내부망 자체 서버 운영 배포 완료 |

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
- 테스트 계획은 `../../04-testing/test-plan/TST-PLAN-001-v0.1.md`를 따른다.
- 배포 계획은 `../../05-deployment/DEP-PLAN-001-v0.1.md`를 따른다.

## 4. 결정 근거
- **결정 근거**: 본 문서는 `GOV-REPORT-004-v0.1.md` 결정에 따라 `DSN-SPEC-001-v0.2.md`를 대체한다.
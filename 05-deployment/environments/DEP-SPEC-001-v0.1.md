# 인프라 설계 명세

## 메타
- **상태**: Superseded
- **버전**: v0.1
- **작성일**: 2026-07-21
- **책임자**: MONINGSUN
- **결정권자**: MONINGSUN

## 관련 문서
- `../../01-planning/requirements/PLN-SPEC-001-v0.3.md`
- `../../01-planning/schedule/PLN-PLAN-001-v0.3.md`
- `../../02-design/architecture/DSN-SPEC-001-v0.3.md`
- `../../03-development/DEV-PLAN-001-v0.3.md`
- `../../04-testing/test-plan/TST-PLAN-001-v0.1.md`
- `../DEP-PLAN-001-v0.1.md`
- `../../00-governance/reviews/GOV-REPORT-004-v0.1.md`

## 1. 목적
게시판 MVP를 local 실행 검증 POC 이후 같은 내부망의 자체 서버에 2026-07-31까지 운영 배포하기 위한 인프라 기준을 정의한다.

## 2. 환경 구분
| 환경 | 목적 | 배포 여부 | 기준 |
| --- | --- | --- | --- |
| local | 개발자 실행, POC, 자동화 테스트 준비 | 배포 아님 | PostgreSQL 연결과 세션 인증 local 검증 |
| internal-prod | 같은 내부망 자체 서버 운영 배포 | 운영 배포 | 2026-07-31까지 운영 배포 완료 |

## 3. 구성 요소
| 구성 요소 | 기준 | 결정 상태 |
| --- | --- | --- |
| Application | 게시판 MVP backend/frontend 실행 단위 | 개발 단계에서 source 구조 확정 |
| Database | PostgreSQL | Decided |
| Authentication | 세션 기반 인증 | Decided |
| Network | 같은 내부망에서 접근 가능한 자체 서버 | Decided |
| QA | 자동화 테스트 이후 운영 직전 일부 수동 QA | Decided |
| Rollback | 배포 단계 세부 산출물에서 절차화 | 후속 결정 |

## 4. 배포 전 조건
- local 환경에서 backend/frontend 실행이 가능해야 한다.
- PostgreSQL 연결 기준이 검증되어야 한다.
- 세션 기반 로그인, 로그아웃, 현재 사용자 확인 흐름이 검증되어야 한다.
- 게시글 목록/상세/작성/수정/관리자 삭제 흐름이 자동화 테스트 대상에 포함되어야 한다.
- 운영 직전 일부 수동 QA 결과가 배포 판단 자료로 정리되어야 한다.

## 5. 내부망 자체 서버 기준
| 항목 | 기준 |
| --- | --- |
| 접근 범위 | 같은 내부망 |
| 외부 공개 | 제외 |
| 유료 호스팅 | 제외 |
| 서버 식별 정보 | 운영 배포 준비 시 별도 확정 |
| 실행 계정 | 운영 배포 준비 시 별도 확정 |
| 포트 | 운영 배포 준비 시 별도 확정 |
| 환경 변수 | 운영 배포 준비 시 별도 확정 |

## 6. 보안 기준
- 세션 기반 인증을 사용한다.
- 게시글 삭제는 관리자 권한에서만 허용한다.
- 내부망 자체 서버 배포 전 외부 공개 접근은 허용하지 않는다.
- DB 접속 정보는 문서 본문에 평문 비밀값으로 기록하지 않는다.

## 7. 인계 항목
- 서버 식별 정보
- 실행 계정
- application 실행 방식
- PostgreSQL 접속 기준
- session 설정 기준
- port 및 방화벽 기준
- rollback 절차
- 운영 직전 QA 결과

## 8. 결정 근거
- **결정 근거**: 본 문서는 `GOV-REPORT-004-v0.1.md`와 `DEP-PLAN-001-v0.1.md` 결정에 따라 작성한다.
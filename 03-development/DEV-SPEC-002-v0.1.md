# 개발 표준

## 메타
- **상태**: Superseded
- **버전**: v0.1
- **작성일**: 2026-07-21
- **책임자**: MONINGSUN
- **결정권자**: MONINGSUN

## 관련 문서
- `DEV-SPEC-001-v0.1.md`
- `DEV-SPEC-003-v0.1.md`
- `../02-design/api/DSN-SPEC-001-v0.2.md`
- `../02-design/database/DSN-SPEC-001-v0.2.md`

## 1. 목적
게시판 MVP 개발 시 backend, frontend, database, test 영역에서 지켜야 할 최소 표준을 정의한다.

## 2. Backend 표준
| 항목 | 표준 |
| --- | --- |
| 언어/프레임워크 | Java, Spring Boot 후보를 POC 후 확정 |
| 보안 | Spring Security 후보를 POC 후 확정 |
| 인증 | 세션 기반 인증 |
| API | REST API와 JSON 요청/응답 기본 |
| 권한 | 비로그인 조회, 로그인 작성, 작성자 수정, 관리자 삭제 |
| 비밀값 | source와 문서에 평문 기록 금지 |

## 3. Frontend 표준
| 항목 | 표준 |
| --- | --- |
| 프레임워크 | React, Next.js 후보를 POC 후 확정 |
| UI 수준 | 기능 중심, 디자인 비용 최소화, 편의성 중심 배치 |
| 화면 범위 | 목록, 상세, 작성, 수정, 회원가입, 로그인 |
| 제외 화면 | 댓글, 첨부파일, 검색, 관리자 페이지 |
| API 연동 | 설계 API 경로와 권한 기준을 따른다 |

## 4. Database 표준
| 항목 | 표준 |
| --- | --- |
| DBMS | PostgreSQL |
| 핵심 엔티티 | User, Post |
| 권한 필드 | User role로 관리자 권한 판단 |
| 수정 권한 | Post authorId와 세션 사용자 id 일치 기준 |
| 삭제 권한 | 세션 사용자 role ADMIN 기준 |
| DDL/DCL | 개발 단계 산출물에서 작성 |

## 5. Test 표준
| 항목 | 표준 |
| --- | --- |
| 자동화 테스트 | 포함 |
| 우선 시나리오 | CRUD, 인증, 권한 |
| 수동 QA | 자동화 테스트 이후 운영 직전 일부 수행 |
| 완료 판단 | 2026-07-31 운영 배포 판단 자료 확보 |

## 6. 결정 근거
- **결정 근거**: 본 문서는 개발 착수 전 공통 개발 표준으로 작성한다.
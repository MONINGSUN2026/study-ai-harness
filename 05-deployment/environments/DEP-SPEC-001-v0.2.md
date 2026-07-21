# 인프라 설계 명세

## 메타
- **상태**: Superseded
- **버전**: v0.2
- **작성일**: 2026-07-21
- **책임자**: MONINGSUN
- **결정권자**: MONINGSUN

## 관련 문서
- `../../00-governance/reviews/GOV-REPORT-006-v0.1.md`
- `../../01-planning/requirements/PLN-SPEC-001-v0.3.md`
- `../../02-design/architecture/DSN-SPEC-001-v0.3.md`
- `../../03-development/infrastructure/DEV-PLAN-001-v0.2.md`
- `../DEP-PLAN-001-v0.3.md`
- `DEP-SPEC-001-v0.1.md`

## 1. 목적
Docker Compose 기반 local 및 내부망 실행 환경의 service, port, database, 환경변수 기준을 정의한다.

## 2. 환경 구분
| 환경 | 목적 | 기준 |
| --- | --- | --- |
| local | 개발자 실행, POC, 자동화 테스트 준비 | Docker Compose로 backend, frontend, db 실행 |
| internal-prod | 같은 내부망 자체 서버 운영 배포 | Docker Compose 기준을 배포 환경에 맞게 적용 |

## 3. Docker Compose service 기준
| Service | 역할 | Host Port | Container Port | 기준 |
| --- | --- | --- | --- | --- |
| `db` | PostgreSQL | `8000` | `5432` | database `TEST_BOARD` 사용 |
| `backend` | Backend API | `8011` | 구현 시 확정 | Spring Boot API |
| `frontend` | Frontend | `8012` | 구현 시 확정 | Next.js UI |

## 4. Database 기준
| 항목 | 기준 |
| --- | --- |
| DBMS | PostgreSQL |
| Database name | `TEST_BOARD` |
| DBA role | 환경변수로 계정과 비밀번호 주입 |
| Application role | 환경변수로 계정과 비밀번호 주입 |
| 접근 범위 | local 또는 내부망 network 기준 |
| 비밀값 기록 | 공식 문서에 실제 계정명과 비밀번호를 기록하지 않음 |

## 5. 환경변수 기준
| 변수 | 목적 |
| --- | --- |
| `DB_NAME` | database name, 기본값 `TEST_BOARD` |
| `DB_HOST` | application에서 접근할 database host |
| `DB_PORT` | application에서 접근할 database port |
| `DB_DBA_USERNAME` | DBA role username |
| `DB_DBA_PASSWORD` | DBA role password |
| `DB_APP_USERNAME` | application role username |
| `DB_APP_PASSWORD` | application role password |
| `BACKEND_PORT` | backend host port, 기본값 `8011` |
| `FRONTEND_PORT` | frontend host port, 기본값 `8012` |

## 6. Network 기준
- local 환경에서는 Docker Compose network를 사용한다.
- internal-prod 환경에서는 같은 내부망 접근만 허용한다.
- 외부 공개 접근은 별도 결정 전까지 허용하지 않는다.
- 회의록의 전체 IP 접근 표현은 local 또는 내부망 network 범위에서의 접근 허용으로 제한해 적용한다.

## 7. 보안 기준
- DB 계정명과 비밀번호는 공식 문서에 기록하지 않는다.
- 비밀값은 환경변수 또는 배포 환경의 secret 관리 방식으로 주입한다.
- application은 DBA role로 접속하지 않는다.
- application은 application role로만 database에 접속한다.
- 운영 비밀값 default를 source나 문서에 기록하지 않는다.

## 8. 인계 항목
- Docker Compose service 이름
- port mapping
- database name
- 환경변수 목록
- DB role 분리 기준
- internal network 접근 기준
- rollback 절차

## 9. 결정 근거
- **결정 근거**: 본 문서는 GOV-REPORT-006 v0.1 결정에 따라 `DEP-SPEC-001-v0.1.md`를 대체한다.
# 개발 계획서

## 메타
- **상태**: Decided
- **버전**: v0.7
- **작성일**: 2026-07-21
- **책임자**: MONINGSUN
- **결정권자**: MONINGSUN

## 관련 문서
- `../01-planning/requirements/PLN-SPEC-001-v0.3.md`
- `../02-design/architecture/DSN-SPEC-001-v0.3.md`
- `DEV-SPEC-001-v0.3.md`
- `DEV-SPEC-002-v0.3.md`
- `infrastructure/DEV-PLAN-001-v0.1.md`
- `../04-testing/test-plan/TST-PLAN-001-v0.1.md`
- `../05-deployment/DEP-PLAN-001-v0.2.md`
- `DEV-PLAN-001-v0.6.md`

## 1. 개발 착수 기준
개발 착수 전 `DEV-SPEC-001-v0.3.md`와 `DEV-SPEC-002-v0.3.md`를 확인한다. 기획 문서는 참조만 하며, 개발 규칙 문서 본문에 기획 내용을 반복하지 않는다.

## 2. 개발 규칙 체계
| 문서 | 용도 |
| --- | --- |
| `DEV-SPEC-001-v0.3.md` | 개발 실행 기준서, framework 사용 방식, 예외 처리 방식 |
| `DEV-SPEC-002-v0.3.md` | naming, 파일 구조, 코드 스타일, import, API, DB, test convention |

## 3. 승인 필요 기준
기획 변경, 요구사항 해석, 기술 선택, 구조 변경, 예외 응답 형식 변경, 추가 기술스택 도입, 보안 또는 운영 영향이 있는 변경은 승인 후 진행한다.

## 4. 개발 인계 기준
- 개발 규칙은 실행 기준서와 코드 컨벤션 2종을 우선한다.
- 추가 기술스택은 회의 안건과 결정 기록을 거쳐 도입한다.
- 환경 차이는 환경변수와 설정으로 분리한다.
- 비밀값은 source, 문서, test fixture에 평문으로 기록하지 않는다.

## 5. 결정 근거
- **결정 근거**: 본 문서는 개발 규칙 상세화에 따라 `DEV-PLAN-001-v0.6.md`를 대체한다.
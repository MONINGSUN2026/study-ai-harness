# 코드 컨벤션

## 메타
- **상태**: Superseded
- **버전**: v0.2
- **작성일**: 2026-07-21
- **책임자**: MONINGSUN
- **결정권자**: MONINGSUN

## 관련 문서
- `../00-governance/reviews/GOV-REPORT-005-v0.1.md`
- `../00-governance/policies/GOV-SPEC-001-v0.1.md`
- `DEV-SPEC-001-v0.2.md`
- `DEV-SPEC-002-v0.1.md`
- `DEV-SPEC-003-v0.1.md`

## 1. 목적
코드, API, DB, test, environment variable, diagram 작성 시 일관된 이름과 구조를 사용하기 위한 컨벤션을 정의한다.

## 2. Backend 컨벤션
| 항목 | 컨벤션 |
| --- | --- |
| package | domain 또는 기능 단위로 구성한다. |
| class | 역할이 드러나는 명사형 이름을 사용한다. |
| method | 동작이 드러나는 동사형 이름을 사용한다. |
| controller | HTTP 요청/응답 처리에 집중한다. |
| service | 업무 규칙과 권한 판단을 담당한다. |
| repository | persistence 접근 책임만 둔다. |
| security | 인증/인가 규칙은 Spring Security 구성으로 명시한다. |

## 3. Frontend 컨벤션
| 항목 | 컨벤션 |
| --- | --- |
| route | 화면 목적이 드러나는 경로를 사용한다. |
| component | 화면 단위와 재사용 단위를 구분한다. |
| state | server state, auth state, form state를 구분한다. |
| action | 권한에 따라 가능한 명령만 노출한다. |
| style | 기능 이해와 사용 편의성을 우선한다. |
| framework | Next.js 구조와 routing 규칙을 따른다. |

## 4. Type 컨벤션
| 항목 | 컨벤션 |
| --- | --- |
| TypeScript unknown | 입력 경계에서만 사용하고 type guard 또는 schema 검증 후 좁힌다. |
| TypeScript Object | 구체 object shape, interface, type alias로 대체한다. |
| Java Object | generic, DTO, domain type으로 대체하고 내부 로직에 전파하지 않는다. |
| nullable | null 가능 여부를 타입과 검증 로직에 명확히 반영한다. |

## 5. API 컨벤션
| 항목 | 컨벤션 |
| --- | --- |
| base path | `/api`를 사용한다. |
| resource path | 복수 명사를 사용한다. |
| path variable | 의미가 드러나는 이름을 사용한다. |
| request body | 목적별 DTO 또는 schema로 검증한다. |
| error response | 민감 정보를 포함하지 않는다. |

## 6. Database 컨벤션
| 항목 | 컨벤션 |
| --- | --- |
| table | 소문자 snake_case를 사용한다. |
| column | 소문자 snake_case를 사용한다. |
| primary key | `id`를 사용한다. |
| foreign key | `<entity>_id` 형식을 사용한다. |
| timestamp | `created_at`, `updated_at`을 사용한다. |
| role | 권한 판단용 role 값을 명확히 관리한다. |

## 7. Environment Variable 컨벤션
| 항목 | 컨벤션 |
| --- | --- |
| naming | 대문자 snake_case를 사용한다. |
| prefix | 영역이 필요한 경우 `APP_`, `DB_`, `SECURITY_`, `NEXT_PUBLIC_` 같은 prefix를 사용한다. |
| secret | 비밀값은 repository에 기록하지 않는다. |
| public frontend value | browser에 노출 가능한 값만 public prefix를 사용한다. |
| default | 운영 비밀값 default를 코드에 넣지 않는다. |

## 8. Test 컨벤션
| 항목 | 컨벤션 |
| --- | --- |
| name | 조건, 행위, 기대 결과가 드러나게 작성한다. |
| priority | 인증, 권한, CRUD 핵심 흐름을 우선한다. |
| fixture | 일반 사용자, 관리자, 게시글 데이터를 구분한다. |
| failure case | 비로그인 작성, 비작성자 수정, 일반 사용자 삭제 실패를 포함한다. |

## 9. Mermaid 컨벤션
| 항목 | 컨벤션 |
| --- | --- |
| 목적 | 구조, 흐름, 관계를 설명할 때 사용한다. |
| 위치 | 짧은 다이어그램은 문서 본문에 포함하고, 긴 다이어그램은 별도 파일로 분리한다. |
| 이름 | 다이어그램 제목은 대상과 목적이 드러나게 작성한다. |
| 보안 | 비밀값과 실제 운영 접속 정보를 포함하지 않는다. |

## 10. 결정 근거
- **결정 근거**: 본 문서는 `../00-governance/reviews/GOV-REPORT-005-v0.1.md` 결정에 따라 `DEV-SPEC-002-v0.1.md`와 `DEV-SPEC-003-v0.1.md`를 대체한다.
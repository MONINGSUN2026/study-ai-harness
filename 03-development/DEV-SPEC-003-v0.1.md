# 개발 컨벤션

## 메타
- **상태**: Superseded
- **버전**: v0.1
- **작성일**: 2026-07-21
- **책임자**: MONINGSUN
- **결정권자**: MONINGSUN

## 관련 문서
- `DEV-SPEC-001-v0.1.md`
- `DEV-SPEC-002-v0.1.md`
- `../02-design/api/DSN-SPEC-001-v0.2.md`

## 1. 목적
게시판 MVP 개발 과정에서 파일, package, API, DB, test, commit 수준의 명명과 작성 관례를 정의한다.

## 2. Repository 컨벤션
| 항목 | 컨벤션 |
| --- | --- |
| 구조 | monorepo 유지, source와 docs directory 분리 |
| 문서 | PMO 문서는 단계별 폴더의 공식 산출물로 관리 |
| project README | 각 project 내부에서 실행/구조/유지보수 정보 중심으로 작성 |
| 비밀값 | repository에 기록하지 않는다 |

## 3. Backend 컨벤션
| 항목 | 컨벤션 |
| --- | --- |
| package | domain 또는 기능 단위로 응집도 있게 구성 |
| class | 역할이 드러나는 명사형 이름 사용 |
| method | 동작이 드러나는 동사형 이름 사용 |
| controller | API 리소스 기준으로 분리 |
| service | 업무 규칙과 권한 판단을 명확히 분리 |
| repository | persistence 접근 책임만 둔다 |

## 4. Frontend 컨벤션
| 항목 | 컨벤션 |
| --- | --- |
| route | 화면 목적이 드러나는 경로 사용 |
| component | 화면 단위와 재사용 단위를 구분 |
| state | 인증 사용자 상태와 화면 입력 상태를 구분 |
| action | 작성, 수정, 삭제 같은 명령은 사용자 권한에 따라 노출 |
| style | 기능 중심 UI와 편의성 배치를 우선 |

## 5. API 컨벤션
| 항목 | 컨벤션 |
| --- | --- |
| base path | `/api` 사용 |
| post 목록 | `GET /api/posts` |
| post 상세 | `GET /api/posts/{postId}` |
| post 작성 | `POST /api/posts` |
| post 수정 | `PUT /api/posts/{postId}` |
| post 삭제 | `DELETE /api/posts/{postId}` |
| auth | `/api/auth/*` 사용 |

## 6. Database 컨벤션
| 항목 | 컨벤션 |
| --- | --- |
| table | 소문자 snake_case 사용 |
| column | 소문자 snake_case 사용 |
| primary key | `id` 사용 |
| foreign key | `<entity>_id` 형식 사용 |
| timestamp | `created_at`, `updated_at` 사용 |
| role | 관리자 판단을 위한 role 값을 유지 |

## 7. Test 컨벤션
| 항목 | 컨벤션 |
| --- | --- |
| 테스트명 | 조건, 행위, 기대 결과가 드러나게 작성 |
| 우선순위 | 인증, 권한, CRUD 핵심 흐름 우선 |
| fixture | 사용자, 관리자, 게시글 데이터를 구분 |
| 실패 검증 | 비로그인 작성, 비작성자 수정, 일반 사용자 삭제 실패 포함 |

## 8. 결정 근거
- **결정 근거**: 본 문서는 개발 착수 전 공통 컨벤션으로 작성한다.
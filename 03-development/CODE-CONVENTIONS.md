# 코드 컨벤션

## 1. Naming 규칙
| 대상 | 규칙 |
| --- | --- |
| Java class/interface/enum | PascalCase |
| Java method/field/local variable | camelCase |
| Java constant | UPPER_SNAKE_CASE |
| TypeScript component/type/interface | PascalCase |
| TypeScript function/variable | camelCase |
| React hook | `use` prefix + Pascal 의미 이름 |
| file/directory | kebab-case 또는 framework 기본 규칙을 따른다. |
| DB table/column | UPPER_SNAKE_CASE |
| DB key column | `<TABLE_NAME>_KEY` |
| API path | 복수 resource 명사와 kebab-case를 사용한다. |
| environment variable | UPPER_SNAKE_CASE |
| test name | 조건, 행위, 기대 결과가 드러나게 작성한다. |

## 2. 파일 구조
### Backend
도메인 중심 구조를 사용한다. **MyBatis 채택에 따라 data access 계층 디렉토리는 `mapper/`로 명명한다**.

```text
backend/src/main/java/<base-package>/
  <domain>/
    controller/
    service/
    mapper/                 ← MyBatis Mapper interface
    dto/
    entity/
  common/
    config/
    exception/
    security/
```

MyBatis XML 매퍼 파일은 다음 위치에 둔다.

```text
backend/src/main/resources/
  mapper/
    <domain>/
      <Domain>Mapper.xml    ← 도메인별 매퍼 XML (예: AuthMapper.xml, PostMapper.xml)
  mybatis/
    mybatis-config.xml      ← MyBatis 공통 설정
```

### Frontend
Next.js App Router 구조를 사용한다.

```text
frontend/src/
  app/
  components/
  features/
  lib/
  types/
```

## 3. 코드 스타일
- 한 함수는 하나의 책임을 우선한다.
- 한 파일은 하나의 주된 책임을 갖도록 유지한다.
- 중첩 조건은 guard clause로 줄인다.
- magic value는 상수, 설정, 환경변수로 분리한다.
- boolean 이름은 의미가 드러나게 작성한다.
- null 가능 값은 검증 후 사용한다.
- 주석은 의도와 제약을 설명할 때만 사용한다.
- dead code와 사용하지 않는 코드는 남기지 않는다.

## 4. Import 규칙
| 항목 | 규칙 |
| --- | --- |
| 순서 | 표준 library, 외부 package, 내부 module 순으로 정렬한다. |
| wildcard | wildcard import는 사용하지 않는다. |
| unused | 사용하지 않는 import는 남기지 않는다. |
| circular | 순환 import를 만들지 않는다. |
| alias | 상대 경로가 깊어지면 alias 또는 module boundary를 검토한다. |
| side effect import | framework 초기화처럼 필요한 경우에만 사용한다. |

## 5. Type 규칙
| 항목 | 규칙 |
| --- | --- |
| TypeScript unknown | 입력 경계에서만 사용하고 type guard 또는 schema 검증 후 좁힌다. |
| TypeScript Object | 구체 object shape, interface, type alias로 대체한다. |
| Java Object | generic, DTO, domain type으로 대체하고 내부 로직에 전파하지 않는다. |
| nullable | null 가능 여부를 타입과 검증 로직에 명확히 반영한다. |

## 6. API 규칙
| 항목 | 규칙 |
| --- | --- |
| base path | `/api`를 사용한다. |
| resource path | 복수 명사를 사용한다. |
| path variable | 의미가 드러나는 이름을 사용한다. |
| request body | 목적별 DTO 또는 schema로 검증한다. |
| error response | `code`, `message`, `details`, `timestamp` 구조를 따른다. |

## 7. Database 규칙
| 항목 | 규칙 |
| --- | --- |
| table | UPPER_SNAKE_CASE를 사용한다. |
| column | UPPER_SNAKE_CASE를 사용한다. |
| primary key | `<TABLE_NAME>_KEY` 형식을 사용한다. |
| foreign key | 참조 대상 table 기준 `<TABLE_NAME>_KEY` 형식을 사용한다. |
| key suffix | key column은 `KEY` suffix를 사용한다. |
| timestamp | `CREATED_AT`, `UPDATED_AT`을 사용한다. |
| role | 권한 판단용 `ROLE` 값을 명확히 관리한다. |
| abbreviation | 의미가 명확한 경우에만 `CNT` 같은 축약어를 사용한다. |

## 8. Environment Variable 규칙
| 항목 | 규칙 |
| --- | --- |
| naming | 대문자 snake_case를 사용한다. |
| prefix | 영역이 필요한 경우 `APP_`, `DB_`, `SECURITY_`, `NEXT_PUBLIC_` 같은 prefix를 사용한다. |
| secret | 비밀값은 repository에 기록하지 않는다. |
| public frontend value | browser에 노출 가능한 값만 public prefix를 사용한다. |
| default | 운영 비밀값 default를 코드에 넣지 않는다. |

## 9. Test 규칙
| 항목 | 규칙 |
| --- | --- |
| name | 조건, 행위, 기대 결과가 드러나게 작성한다. |
| priority | 인증, 권한, CRUD 핵심 흐름을 우선한다. |
| fixture | 일반 사용자, 관리자, 게시글 데이터를 구분한다. |
| failure case | 비로그인 작성, 비작성자 수정, 일반 사용자 삭제 실패를 포함한다. |

## 10. Mermaid 규칙
| 항목 | 규칙 |
| --- | --- |
| 목적 | 구조, 흐름, 관계를 설명할 때 사용한다. |
| 위치 | 짧은 다이어그램은 문서 본문에 포함하고, 긴 다이어그램은 별도 파일로 분리한다. |
| 이름 | 다이어그램 제목은 대상과 목적이 드러나게 작성한다. |
| 보안 | 비밀값과 실제 운영 접속 정보를 포함하지 않는다. |

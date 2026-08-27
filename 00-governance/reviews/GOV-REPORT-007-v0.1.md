# 2026-07-23 backend data access 디렉토리 명명 결정 기록

## 메타
- **상태**: Decided
- **버전**: v0.1
- **일자**: 2026-07-23
- **책임자**: MONINGSUN
- **결정권자**: MONINGSUN
- **원문 증빙**: orchestrator (main agent) judgment — 사용자 goal 기반

## 1. 결정 사항
- backend domain의 data access 디렉토리는 `repository/`가 아닌 **`mapper/`** 로 명명한다.
- MyBatis의 표준 mapper 명명과 Spring Boot `@MapperScan`의 패키지 명명 관례를 따른다.
- MyBatis XML 매퍼는 `src/main/resources/mapper/<domain>/<Domain>Mapper.xml` 위치에 둔다.

## 2. 배경
backend 스캐폴딩 구현 시 DEV-SPEC-002 v0.4 §3는 `<domain>/repository/`를 명시하고 있으나, ORM으로 MyBatis를 채택함에 따라 다음 이유로 `mapper/`가 더 자연스럽다.

- MyBatis는 "Mapper interface + XML" 형태로 data access를 표현한다. Spring Boot는 `@MapperScan`으로 mapper interface를 스캔하며, 패키지/디렉토리 명명도 `mapper`가 관례이다.
- JPA/Hibernate와 같이 "Repository" abstraction을 사용하는 경우 `repository/`가 의미와 일치하지만, MyBatis에서는 `mapper`가 표준이다.
- 스캐폴딩 구현 시점(v0.4 작성 시점)부터 이미 `MyBatisConfig.@MapperScan(basePackages = "com.testboard.backend..mapper")`, `application.yml`의 `mapper-locations: classpath:mapper/**/*.xml` 등이 `mapper/`로 일관되게 작성되어 있다. spec이 `repository/`를 고수하면 후속 도메인 작업자가 spec에 따라 `repository/`로 만들거나, 구현에 맞춰 `mapper/`로 만드는 두 갈래 길이 발생한다.

담당자(orchestrator) 판단으로 spec을 구현에 맞춰 갱신한다 (AGENTS.md §4 "정식 문서는 회의 또는 담당자 판단으로 결정된 사항만 기록").

## 3. 적용 범위
- 코드 컨벤션
- backend 스캐폴딩 및 후속 도메인 (auth, post) 구현
- MyBatis Mapper interface / XML 위치

## 4. 영향받는 문서
- `../../03-development/DEV-SPEC-002-v0.4.md` → `DEV-SPEC-002-v0.5.md`로 supersede
- `../../03-development/DEV-SPEC-002-v0.4.md`는 `DEV-SPEC-002-archived-v0.4.md`로 보존

## 5. 후속 조치
- DEV-SPEC-002 v0.5를 Decided로 발행한다.
- 기존 v0.4는 Superseded 상태로 archived 파일로 보존한다.
- 구현 측은 변경 없음 (이미 `mapper/`를 사용 중).
- strict-reviewer 2차 리뷰의 Major #6은 본 결정으로 종결한다.

## 6. 참고
- 본 결정은 strict-reviewer 2차 리뷰의 Major #6 (spec `repository/` vs 구현 `mapper/`)을 해소하기 위해 orchestrator가 사용자 goal("Major 0건까지 진행")에 따라 내렸다.
- 추후 ORM을 JPA 등으로 교체할 경우 동일 결정 흐름(spec 갱신 + GOV-REPORT 추가)으로 repository/ 명명을 재검토한다.

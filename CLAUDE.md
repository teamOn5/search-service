# search-service

MSA 프로젝트(teamOn5)의 검색 서버. Java + Spring Boot, 모듈별 레이어드 아키텍처.
검색 데이터 저장소는 MongoDB를 사용한다. 라이브 등 다른 서비스의 데이터 변경은 Kafka 이벤트로 받아 검색 인덱스에 반영하는 것을 기본으로 한다.

## 상세 문서

작업과 관련된 문서를 먼저 읽는다.

| 문서 | 내용 | 읽어야 할 때 |
|---|---|---|
| [docs/code-style.md](docs/code-style.md) | 포맷, import, 주석, 테스트 작성 규칙 | 코드나 테스트를 작성·수정할 때 |
| [docs/common-module.md](docs/common-module.md) | common-core/web/monitoring/event 클래스와 규칙 | 공통 모듈 클래스를 쓰거나 설정을 추가할 때 |
| [docs/git-workflow.md](docs/git-workflow.md) | 브랜치, 커밋 메시지, 커밋 전 검수, PR 템플릿, CI/CD | 커밋·push·PR을 요청받았을 때 (반드시) |

## 빌드 및 실행

```bash
./gradlew build        # Windows: gradlew.bat build
./gradlew test
./gradlew bootRun
```

- 공통 모듈을 GitHub Packages에서 받으므로 `gradle.properties`에 `githubUsername`, `githubToken`이 있어야 한다. 이 파일은 `.gitignore` 대상이므로 절대 커밋하지 않는다.
- `jar` 태스크가 비활성화되어 있어 bootJar만 생성된다. Dockerfile은 `build/libs/*.jar`를 복사한다.
- 접속 정보는 환경변수로 받는다: `SPRING_DATA_MONGODB_URI`, `SPRING_KAFKA_BOOTSTRAP_SERVERS`, `EUREKA_CLIENT_SERVICEURL_DEFAULTZONE`
- 로컬 개발: `.env.example`을 `.env`로 복사하고 `docker compose -f docker-compose-local.yml up -d`로 Kafka를 띄운다. 앱은 `spring.config.import`로 루트의 `.env`를 읽는다. `.env`는 커밋하지 않는다.
- MongoDB는 Atlas를 쓰며 로컬에서도 `SPRING_DATA_MONGODB_URI`로 Atlas에 직접 연결한다. 로컬 Mongo 컨테이너는 두지 않는다. 그래서 로컬 실행은 실제 DB를 대상으로 하므로 쓰기 작업에 주의한다.
- Kafka(9094)는 live-service 로컬 환경(9092)과 포트가 겹치지 않게 잡았다.
- 테스트는 `test` 프로필(`src/test/resources/application-test.yaml`)로 외부 인프라 없이 컨텍스트를 띄운다.
- 개발 서버 배포용 compose(`docker-compose.dev.yml`)와 `deploy-dev.yml`, 운영용 `docker-compose.prod.yml`과 `deploy-prod.yml`은 이 저장소에서 관리한다. 운영 EC2 주소·배포 시크릿은 GitHub Secrets로 주입한다.
- CI(`.github/workflows/ci.yml`)는 push/PR마다 `./gradlew clean build`를 실행한다.

## 기술 스택

| 항목 | 값 |
|---|---|
| 언어 | Java 17 |
| 프레임워크 | Spring Boot 4.0.9, Spring Cloud 2025.1.4 (Eureka, OpenFeign) |
| 검색 저장소 | MongoDB Atlas (Atlas Search `$search` 사용) |
| 이벤트 | Kafka (Spring Kafka) |
| 공통 모듈 | common-core, common-web, common-monitoring, common-event (GitHub Packages) |
| API 문서 | springdoc-openapi (`/swagger-ui.html`) |
| 빌드 | Gradle 9.6 (wrapper) |

## 패키지 구조

`com.teamon5.livepick.search` 하위에 도메인별 패키지를 만들고, 각 도메인은 live-service와 같은 레이어로 나눈다.

```
com.teamon5.livepick.search
└── live                          # 라이브 검색 도메인
    ├── application
    │   ├── client                # 외부 서비스 호출 포트
    │   ├── dto                   # 유스케이스 입출력 DTO
    │   └── service               # 검색 유스케이스 구현
    ├── domain
    │   ├── exception             # 도메인 예외와 에러 코드
    │   ├── model                 # 도메인 모델
    │   └── repository            # 저장소 인터페이스
    ├── infrastructure
    │   ├── kafka                 # 이벤트 수신 리스너, 인덱스 반영
    │   └── mongodb
    │       ├── document          # Atlas 컬렉션 문서 매핑
    │       └── repository        # Atlas Search 쿼리 구현
    └── presentation
        ├── controller            # 검색 REST API
        └── dto                   # 요청·응답 DTO
```

- 빈 패키지는 `package-info.java`로 유지한다(Git은 빈 디렉터리를 추적하지 않는다).

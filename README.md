# search-service

teamOn5 MSA의 검색 서버. 자세한 규칙은 [CLAUDE.md](CLAUDE.md)와 [docs](docs) 를 참고한다.

## 로컬 실행

```bash
cp .env.example .env                              # Windows: copy .env.example .env  (SPRING_DATA_MONGODB_URI에 Atlas URI 입력)
docker compose -f docker-compose-local.yml up -d  # Kafka (MongoDB는 Atlas 사용)
./gradlew bootRun                                 # Windows: gradlew.bat bootRun
```

- 공통 모듈은 GitHub Packages에서 받는다. `gradle.properties`에 `githubUsername`, `githubToken`을 넣는다 (커밋 금지).
- Swagger UI: http://localhost:8082/swagger-ui.html

## 브랜치

- 작업 브랜치: `{타입}/#{이슈번호}-{이름}` (예: `feat/#1-search-init`)
- PR 대상: `develop` (운영 배포 브랜치는 `main`)
- 자세한 내용은 [docs/git-workflow.md](docs/git-workflow.md)

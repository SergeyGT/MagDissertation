# Test Prioritization Platform

A modular Spring Boot and React platform for analyzing repository changes and prioritizing automated tests.
The graph-based ranking engine is the research core and combines coverage, direct and transitive dependencies,
change scale, component criticality, and test failure history.

## Technology

- Java 21 and Spring Boot 3.5
- PostgreSQL with Flyway
- JPA, Spring Security, Actuator, OpenAPI
- JGit and JavaParser
- React 19, TypeScript, Vite, TanStack Query, Recharts
- Docker Compose

## Local development

### Backend

```powershell
.\mvnw.cmd spring-boot:run
```

The default profile uses an in-memory H2 database. PostgreSQL can be started with Docker Compose:

```powershell
docker compose up --build
```

- API: `http://localhost:8080`
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- Health: `http://localhost:8080/actuator/health`
- Frontend: `http://localhost:5173`

### Frontend

```powershell
cd frontend
npm install
npm run dev
```

## Priority formula

For a test `t`:

`P(t) = 0.30*C + 0.20*D + 0.10*T + 0.15*S + 0.10*K + 0.15*H`

where `C` is changed-code coverage, `D` is direct graph dependency, `T` is transitive graph dependency,
`S` is change scale, `K` is component criticality, and `H` is failure history. Every factor is normalized
to `[0,1]`. Deterministic tie-breaking keeps rankings reproducible.

The weight values can be overridden through `prioritization.weights.*` properties. Startup rejects
negative, non-finite, or non-normalized weight sets whose sum is not exactly 1.

## Repository analysis

The backend clones or updates HTTP(S), SSH or Git SSH repository URLs with JGit. A queued analysis
resolves the requested base and target revisions, computes the real JGit diff, and extracts changed
Java classes and method names with JavaParser. JUnit tests are discovered from test sources and
JaCoCo XML reports are used when available.

## Test execution

Test execution accepts only Maven or Gradle and allows test names matching a restricted Java test-name
pattern. It starts the repository's own wrapper when present and applies a configurable timeout.
Surefire XML reports are parsed into persisted PASSED/FAILED results.

## Per-test change coverage

After running a repository analysis and discovering tests, use **Measure coverage** in the UI.
The backend runs each discovered Maven test method separately with JaCoCo, creates an isolated
execution-data file and XML report for that test, then stores line coverage only for changed
production classes. The test's displayed coverage is the line-weighted ratio:

`covered lines in changed production classes / all measured lines in changed production classes`

An unmeasured test is represented as unavailable, not as zero. Isolated test runs can be slow because
the Maven build is invoked once per discovered method. Currently this per-test measurement requires
a Maven project with a root `pom.xml`; Gradle per-test coverage is not yet supported.

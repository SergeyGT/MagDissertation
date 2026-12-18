# REST API

| Method | Path | Purpose |
|---|---|---|
| POST | `/api/v1/projects` | Create project |
| GET | `/api/v1/projects` | List projects |
| GET | `/api/v1/projects/{projectId}` | Get project |
| PUT | `/api/v1/projects/{projectId}` | Update project |
| DELETE | `/api/v1/projects/{projectId}` | Delete project |
| POST | `/api/v1/prioritization` | Rank test candidates |
| POST | `/api/v1/analysis` | Queue repository analysis |
| GET | `/api/v1/analysis/{analysisId}` | Get analysis status |
| GET | `/api/v1/analysis/{analysisId}/changes` | List real diff changes |
| POST | `/api/v1/analysis/{analysisId}/tests/discover` | Discover JUnit tests |
| GET | `/api/v1/analysis/{analysisId}/tests` | List discovered tests |
| POST | `/api/v1/analysis/{analysisId}/dependencies/build` | Build dependency graph |
| GET | `/api/v1/analysis/{analysisId}/dependencies` | Get graph nodes and edges |
| POST | `/api/v1/executions` | Queue Maven or Gradle test execution |
| GET | `/api/v1/executions/{executionId}` | Get execution status |
| GET | `/api/v1/executions/{executionId}/results` | Get Surefire execution results |
| POST | `/api/v1/experiments` | Create a measured experiment |
| GET | `/api/v1/experiments/{experimentId}/results` | Get real APFD and timing results |

Swagger/OpenAPI UI is available at `/swagger-ui.html`.

# Architecture

The system is a modular monolith: a Spring Boot backend and a separate React/Vite frontend communicate
through REST API. Feature packages separate project management, repository analysis, change analysis,
dependency graph, test discovery, prioritization, execution, and experiments.

## Backend package layout

- `config`: application infrastructure configuration
- `common`: shared exceptions and response types
- `project`: project CRUD and repository metadata
- `repository_analysis`: Git/JGit operations and repository history
- `change_analysis`: diff and changed-component analysis
- `dependency_graph`: in-memory graph model and graph traversal
- `test_discovery`: JUnit test discovery and coverage association
- `prioritization`: strategy interface and ranking implementations
- `test_execution`: Maven/Gradle process execution
- `experiment`: baseline and comparative metrics

## Core data model

The database stores projects, analyses, code changes, components, graph nodes and edges, test cases,
coverage, prioritization results and factors, executions and execution results, experiments and
experiment results. Flyway migrations own the physical PostgreSQL schema. Graph nodes and edges are
stored as separate queryable records rather than as a single JSON document.

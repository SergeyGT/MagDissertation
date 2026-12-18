CREATE TABLE projects (
    id UUID PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    description VARCHAR(2000),
    repository_url VARCHAR(1000),
    default_branch VARCHAR(200) DEFAULT 'main',
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

CREATE TABLE analyses (
    id UUID PRIMARY KEY,
    project_id UUID NOT NULL REFERENCES projects(id) ON DELETE CASCADE,
    base_revision VARCHAR(255) NOT NULL,
    target_revision VARCHAR(255) NOT NULL,
    status VARCHAR(32) NOT NULL,
    created_at TIMESTAMP NOT NULL
);

CREATE TABLE test_cases (
    id UUID PRIMARY KEY,
    project_id UUID REFERENCES projects(id) ON DELETE CASCADE,
    class_name VARCHAR(500) NOT NULL,
    method_name VARCHAR(500) NOT NULL,
    source_path VARCHAR(1000),
    coverage_ratio DOUBLE PRECISION,
    failure_history_ratio DOUBLE PRECISION,
    created_at TIMESTAMP NOT NULL
);

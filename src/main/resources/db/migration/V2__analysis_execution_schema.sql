ALTER TABLE analyses ADD COLUMN error_message VARCHAR(4000);
ALTER TABLE analyses ADD COLUMN base_revision_name VARCHAR(255);
ALTER TABLE analyses ADD COLUMN target_revision_name VARCHAR(255);

CREATE TABLE code_components (
    id UUID PRIMARY KEY,
    analysis_id UUID NOT NULL REFERENCES analyses(id) ON DELETE CASCADE,
    type VARCHAR(32) NOT NULL,
    qualified_name VARCHAR(1000) NOT NULL,
    source_path VARCHAR(1000),
    start_line INTEGER,
    end_line INTEGER,
    criticality DOUBLE PRECISION NOT NULL DEFAULT 0.5
);

CREATE TABLE code_changes (
    id UUID PRIMARY KEY,
    analysis_id UUID NOT NULL REFERENCES analyses(id) ON DELETE CASCADE,
    file_path VARCHAR(1000) NOT NULL,
    change_type VARCHAR(32) NOT NULL,
    added_lines INTEGER NOT NULL,
    deleted_lines INTEGER NOT NULL,
    changed_methods VARCHAR(4000),
    changed_classes VARCHAR(4000)
);

CREATE TABLE graph_nodes (
    id UUID PRIMARY KEY,
    analysis_id UUID NOT NULL REFERENCES analyses(id) ON DELETE CASCADE,
    node_type VARCHAR(32) NOT NULL,
    qualified_name VARCHAR(1000) NOT NULL,
    source_path VARCHAR(1000),
    changed BOOLEAN NOT NULL DEFAULT FALSE,
    UNIQUE (analysis_id, qualified_name)
);

CREATE TABLE graph_edges (
    id UUID PRIMARY KEY,
    analysis_id UUID NOT NULL REFERENCES analyses(id) ON DELETE CASCADE,
    source_id UUID NOT NULL REFERENCES graph_nodes(id) ON DELETE CASCADE,
    target_id UUID NOT NULL REFERENCES graph_nodes(id) ON DELETE CASCADE,
    edge_type VARCHAR(32) NOT NULL
);

ALTER TABLE test_cases ADD COLUMN analysis_id UUID REFERENCES analyses(id) ON DELETE CASCADE;
ALTER TABLE test_cases ADD COLUMN test_status VARCHAR(32);

CREATE TABLE test_coverage (
    id UUID PRIMARY KEY,
    test_case_id UUID NOT NULL REFERENCES test_cases(id) ON DELETE CASCADE,
    component_id UUID REFERENCES code_components(id) ON DELETE CASCADE,
    method_name VARCHAR(1000),
    covered_lines INTEGER NOT NULL,
    missed_lines INTEGER NOT NULL,
    ratio DOUBLE PRECISION NOT NULL
);

CREATE TABLE prioritization_results (
    id UUID PRIMARY KEY,
    analysis_id UUID REFERENCES analyses(id) ON DELETE CASCADE,
    strategy VARCHAR(64) NOT NULL,
    created_at TIMESTAMP NOT NULL
);

CREATE TABLE prioritization_factors (
    id UUID PRIMARY KEY,
    result_id UUID NOT NULL REFERENCES prioritization_results(id) ON DELETE CASCADE,
    test_case_id UUID NOT NULL REFERENCES test_cases(id) ON DELETE CASCADE,
    factor_name VARCHAR(100) NOT NULL,
    factor_value DOUBLE PRECISION NOT NULL,
    weight DOUBLE PRECISION NOT NULL,
    contribution DOUBLE PRECISION NOT NULL
);

CREATE TABLE test_executions (
    id UUID PRIMARY KEY,
    analysis_id UUID REFERENCES analyses(id) ON DELETE CASCADE,
    status VARCHAR(32) NOT NULL,
    build_tool VARCHAR(32) NOT NULL,
    started_at TIMESTAMP,
    finished_at TIMESTAMP,
    exit_code INTEGER,
    output_log VARCHAR(8000),
    error_message VARCHAR(4000)
);

CREATE TABLE test_execution_results (
    id UUID PRIMARY KEY,
    execution_id UUID NOT NULL REFERENCES test_executions(id) ON DELETE CASCADE,
    test_class VARCHAR(500) NOT NULL,
    test_method VARCHAR(500),
    status VARCHAR(32) NOT NULL,
    duration_ms BIGINT,
    error_message VARCHAR(4000)
);

CREATE TABLE experiments (
    id UUID PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    analysis_id UUID NOT NULL REFERENCES analyses(id) ON DELETE CASCADE,
    status VARCHAR(32) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    finished_at TIMESTAMP
);

CREATE TABLE experiment_results (
    id UUID PRIMARY KEY,
    experiment_id UUID NOT NULL REFERENCES experiments(id) ON DELETE CASCADE,
    strategy VARCHAR(64) NOT NULL,
    apfd DOUBLE PRECISION,
    precision DOUBLE PRECISION,
    recall DOUBLE PRECISION,
    time_to_first_failure_ms BIGINT,
    total_execution_ms BIGINT,
    analysis_ms BIGINT
);

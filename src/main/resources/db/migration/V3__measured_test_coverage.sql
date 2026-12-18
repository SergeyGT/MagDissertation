ALTER TABLE test_cases ALTER COLUMN coverage_ratio DROP NOT NULL;
ALTER TABLE test_coverage ADD COLUMN component_name VARCHAR(1000);

CREATE TABLE coverage_jobs (
    id UUID PRIMARY KEY,
    analysis_id UUID NOT NULL REFERENCES analyses(id) ON DELETE CASCADE,
    status VARCHAR(32) NOT NULL,
    total_tests INTEGER NOT NULL,
    completed_tests INTEGER NOT NULL DEFAULT 0,
    error_message VARCHAR(4000),
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

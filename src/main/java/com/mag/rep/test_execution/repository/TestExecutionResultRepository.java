package com.mag.rep.test_execution.repository;

import com.mag.rep.test_execution.entity.TestExecutionResult;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface TestExecutionResultRepository extends JpaRepository<TestExecutionResult, UUID> {
    List<TestExecutionResult> findByExecutionId(UUID executionId);
}

package com.mag.rep.test_execution.repository;

import com.mag.rep.test_execution.entity.TestExecution;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface TestExecutionRepository extends JpaRepository<TestExecution, UUID> {
}

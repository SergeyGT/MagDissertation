package com.mag.rep.test_discovery.repository;

import com.mag.rep.test_discovery.entity.TestCoverage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface TestCoverageRepository extends JpaRepository<TestCoverage, UUID> {
    List<TestCoverage> findByTestCaseId(UUID testCaseId);
    void deleteByTestCaseId(UUID testCaseId);
}

package com.mag.rep.test_discovery.repository;

import com.mag.rep.test_discovery.entity.TestCase;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface TestCaseRepository extends JpaRepository<TestCase, UUID> {
    List<TestCase> findByAnalysisId(UUID analysisId);
    void deleteByAnalysisId(UUID analysisId);
}

package com.mag.rep.test_discovery.repository;

import com.mag.rep.test_discovery.entity.CoverageJob;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface CoverageJobRepository extends JpaRepository<CoverageJob, UUID> {
    Optional<CoverageJob> findTopByAnalysisIdOrderByCreatedAtDesc(UUID analysisId);
}

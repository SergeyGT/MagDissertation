package com.mag.rep.repository_analysis.repository;

import com.mag.rep.repository_analysis.entity.Analysis;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface AnalysisRepository extends JpaRepository<Analysis, UUID> {
}

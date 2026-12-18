package com.mag.rep.change_analysis.repository;

import com.mag.rep.change_analysis.entity.CodeChange;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CodeChangeRepository extends JpaRepository<CodeChange, UUID> {
    List<CodeChange> findByAnalysisId(UUID analysisId);
}

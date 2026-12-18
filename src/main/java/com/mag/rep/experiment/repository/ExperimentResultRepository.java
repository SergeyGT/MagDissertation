package com.mag.rep.experiment.repository;

import com.mag.rep.experiment.entity.ExperimentResult;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ExperimentResultRepository extends JpaRepository<ExperimentResult, UUID> {
    List<ExperimentResult> findByExperimentId(UUID experimentId);
}

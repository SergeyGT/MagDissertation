package com.mag.rep.experiment.repository;

import com.mag.rep.experiment.entity.Experiment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ExperimentRepository extends JpaRepository<Experiment, UUID> {
}

package com.mag.rep.experiment.controller;

import com.mag.rep.experiment.dto.ExperimentRequest;
import com.mag.rep.experiment.dto.ExperimentResponse;
import com.mag.rep.experiment.dto.ExperimentResultResponse;
import com.mag.rep.experiment.entity.Experiment;
import com.mag.rep.experiment.entity.ExperimentResult;
import com.mag.rep.experiment.service.ExperimentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/experiments")
public class ExperimentController {
    private final ExperimentService experimentService;

    public ExperimentController(ExperimentService experimentService) {
        this.experimentService = experimentService;
    }

    @PostMapping
    public ResponseEntity<ExperimentResponse> create(@Valid @RequestBody ExperimentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(experimentService.create(request)));
    }

    @GetMapping
    public List<ExperimentResponse> findAll() {
        return experimentService.findAll().stream().map(this::toResponse).toList();
    }

    @GetMapping("/{experimentId}")
    public ExperimentResponse find(@PathVariable UUID experimentId) {
        return toResponse(experimentService.find(experimentId));
    }

    @GetMapping("/{experimentId}/results")
    public List<ExperimentResultResponse> results(@PathVariable UUID experimentId) {
        return experimentService.results(experimentId).stream()
            .map(result -> new ExperimentResultResponse(
                result.getId(), result.getStrategy(), result.getApfd(),
                result.getPrecision(), result.getRecall(),
                result.getTimeToFirstFailureMs(), result.getTotalExecutionMs(),
                result.getAnalysisMs()
            ))
            .toList();
    }

    private ExperimentResponse toResponse(Experiment experiment) {
        return new ExperimentResponse(
            experiment.getId(), experiment.getName(),
            experiment.getAnalysis().getId(), experiment.getStatus(),
            experiment.getCreatedAt(), experiment.getFinishedAt()
        );
    }
}

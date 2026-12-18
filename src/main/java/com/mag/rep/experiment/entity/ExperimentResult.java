package com.mag.rep.experiment.entity;

import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "experiment_results")
public class ExperimentResult {
    @Id
    private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "experiment_id")
    private Experiment experiment;
    @Column(nullable = false)
    private String strategy;
    private Double apfd;
    private Double precision;
    private Double recall;
    @Column(name = "time_to_first_failure_ms")
    private Long timeToFirstFailureMs;
    @Column(name = "total_execution_ms")
    private Long totalExecutionMs;
    @Column(name = "analysis_ms")
    private Long analysisMs;

    protected ExperimentResult() {
    }

    public ExperimentResult(Experiment experiment, String strategy, Double apfd,
                            Double precision, Double recall, Long timeToFirstFailureMs,
                            Long totalExecutionMs, Long analysisMs) {
        this.id = UUID.randomUUID();
        this.experiment = experiment;
        this.strategy = strategy;
        this.apfd = apfd;
        this.precision = precision;
        this.recall = recall;
        this.timeToFirstFailureMs = timeToFirstFailureMs;
        this.totalExecutionMs = totalExecutionMs;
        this.analysisMs = analysisMs;
    }

    public UUID getId() { return id; }
    public String getStrategy() { return strategy; }
    public Double getApfd() { return apfd; }
    public Double getPrecision() { return precision; }
    public Double getRecall() { return recall; }
    public Long getTimeToFirstFailureMs() { return timeToFirstFailureMs; }
    public Long getTotalExecutionMs() { return totalExecutionMs; }
    public Long getAnalysisMs() { return analysisMs; }
}

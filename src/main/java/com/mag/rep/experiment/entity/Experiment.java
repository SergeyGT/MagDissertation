package com.mag.rep.experiment.entity;

import com.mag.rep.repository_analysis.entity.Analysis;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "experiments")
public class Experiment {
    @Id
    private UUID id;
    @Column(nullable = false)
    private String name;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "analysis_id")
    private Analysis analysis;
    @Column(nullable = false)
    private String status;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
    @Column(name = "finished_at")
    private Instant finishedAt;

    protected Experiment() {
    }

    public Experiment(String name, Analysis analysis) {
        this.id = UUID.randomUUID();
        this.name = name;
        this.analysis = analysis;
        this.status = "CREATED";
        this.createdAt = Instant.now();
    }

    public UUID getId() { return id; }
    public String getName() { return name; }
    public Analysis getAnalysis() { return analysis; }
    public String getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getFinishedAt() { return finishedAt; }
    public void finish() { this.status = "COMPLETED"; this.finishedAt = Instant.now(); }
}

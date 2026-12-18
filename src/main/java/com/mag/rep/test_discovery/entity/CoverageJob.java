package com.mag.rep.test_discovery.entity;

import com.mag.rep.repository_analysis.entity.Analysis;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "coverage_jobs")
public class CoverageJob {
    @Id
    private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "analysis_id")
    private Analysis analysis;
    @Column(nullable = false)
    private String status;
    @Column(name = "total_tests", nullable = false)
    private int totalTests;
    @Column(name = "completed_tests", nullable = false)
    private int completedTests;
    @Column(name = "error_message")
    private String errorMessage;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected CoverageJob() {
    }

    public CoverageJob(Analysis analysis, int totalTests) {
        this.id = UUID.randomUUID();
        this.analysis = analysis;
        this.status = "QUEUED";
        this.totalTests = totalTests;
        this.completedTests = 0;
        this.createdAt = Instant.now();
        this.updatedAt = this.createdAt;
    }

    public UUID getId() { return id; }
    public Analysis getAnalysis() { return analysis; }
    public String getStatus() { return status; }
    public int getTotalTests() { return totalTests; }
    public int getCompletedTests() { return completedTests; }
    public String getErrorMessage() { return errorMessage; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }

    public void start() { status = "RUNNING"; updatedAt = Instant.now(); }
    public void progress(int completedTests) {
        this.completedTests = completedTests;
        this.updatedAt = Instant.now();
    }
    public void complete() { status = "COMPLETED"; updatedAt = Instant.now(); }
    public void completeWithWarnings(String errorMessage) {
        status = "COMPLETED_WITH_WARNINGS";
        this.errorMessage = errorMessage;
        updatedAt = Instant.now();
    }
    public void fail(String errorMessage) {
        status = "FAILED";
        this.errorMessage = errorMessage;
        updatedAt = Instant.now();
    }
}

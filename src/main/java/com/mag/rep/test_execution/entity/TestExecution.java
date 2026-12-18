package com.mag.rep.test_execution.entity;

import com.mag.rep.repository_analysis.entity.Analysis;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "test_executions")
public class TestExecution {
    @Id
    private UUID id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "analysis_id")
    private Analysis analysis;
    @Column(nullable = false)
    private String status;
    @Column(name = "build_tool", nullable = false)
    private String buildTool;
    @Column(name = "started_at")
    private Instant startedAt;
    @Column(name = "finished_at")
    private Instant finishedAt;
    @Column(name = "exit_code")
    private Integer exitCode;
    @Column(name = "output_log")
    private String outputLog;
    @Column(name = "error_message")
    private String errorMessage;

    protected TestExecution() {
    }

    public TestExecution(Analysis analysis, String buildTool) {
        this.id = UUID.randomUUID();
        this.analysis = analysis;
        this.status = "QUEUED";
        this.buildTool = buildTool;
    }

    public UUID getId() { return id; }
    public Analysis getAnalysis() { return analysis; }
    public String getStatus() { return status; }
    public String getBuildTool() { return buildTool; }
    public Instant getStartedAt() { return startedAt; }
    public Instant getFinishedAt() { return finishedAt; }
    public Integer getExitCode() { return exitCode; }
    public String getOutputLog() { return outputLog; }
    public String getErrorMessage() { return errorMessage; }

    public void running() {
        status = "RUNNING";
        startedAt = Instant.now();
    }
    public void finish(int exitCode, String output) {
        this.exitCode = exitCode;
        this.outputLog = output.length() > 8000 ? output.substring(0, 8000) : output;
        this.status = exitCode == 0 ? "COMPLETED" : "FAILED";
        this.finishedAt = Instant.now();
    }
    public void fail(String message) {
        this.status = "FAILED";
        this.errorMessage = message;
        this.finishedAt = Instant.now();
    }
}

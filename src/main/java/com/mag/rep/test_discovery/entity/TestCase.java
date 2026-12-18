package com.mag.rep.test_discovery.entity;

import com.mag.rep.project.entity.Project;
import com.mag.rep.repository_analysis.entity.Analysis;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "test_cases")
public class TestCase {
    @Id
    private UUID id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id")
    private Project project;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "analysis_id")
    private Analysis analysis;
    @Column(name = "class_name", nullable = false)
    private String className;
    @Column(name = "method_name", nullable = false)
    private String methodName;
    @Column(name = "source_path")
    private String sourcePath;
    @Column(name = "coverage_ratio")
    private Double coverageRatio;
    @Column(name = "failure_history_ratio")
    private Double failureHistoryRatio;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected TestCase() {
    }

    public TestCase(Project project, Analysis analysis, String className,
                    String methodName, String sourcePath) {
        this.id = UUID.randomUUID();
        this.project = project;
        this.analysis = analysis;
        this.className = className;
        this.methodName = methodName;
        this.sourcePath = sourcePath;
        this.coverageRatio = null;
        this.failureHistoryRatio = 0.0;
        this.createdAt = Instant.now();
    }

    public UUID getId() { return id; }
    public String getClassName() { return className; }
    public String getMethodName() { return methodName; }
    public String getSourcePath() { return sourcePath; }
    public Double getCoverageRatio() { return coverageRatio; }
    public Double getFailureHistoryRatio() { return failureHistoryRatio; }
    public void setCoverageRatio(Double coverageRatio) { this.coverageRatio = coverageRatio; }
    public void setFailureHistoryRatio(Double failureHistoryRatio) { this.failureHistoryRatio = failureHistoryRatio; }
}

package com.mag.rep.test_execution.entity;

import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "test_execution_results")
public class TestExecutionResult {
    @Id
    private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "execution_id")
    private TestExecution execution;
    @Column(name = "test_class", nullable = false)
    private String testClass;
    @Column(name = "test_method")
    private String testMethod;
    @Column(nullable = false)
    private String status;
    @Column(name = "duration_ms")
    private Long durationMs;
    @Column(name = "error_message")
    private String errorMessage;

    protected TestExecutionResult() {
    }

    public TestExecutionResult(TestExecution execution, String testClass,
                               String testMethod, String status,
                               long durationMs, String errorMessage) {
        this.id = UUID.randomUUID();
        this.execution = execution;
        this.testClass = testClass;
        this.testMethod = testMethod;
        this.status = status;
        this.durationMs = durationMs;
        this.errorMessage = errorMessage;
    }

    public UUID getId() { return id; }
    public String getTestClass() { return testClass; }
    public String getTestMethod() { return testMethod; }
    public String getStatus() { return status; }
    public Long getDurationMs() { return durationMs; }
    public String getErrorMessage() { return errorMessage; }
}

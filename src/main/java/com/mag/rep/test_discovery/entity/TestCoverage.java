package com.mag.rep.test_discovery.entity;

import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "test_coverage")
public class TestCoverage {
    @Id
    private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "test_case_id")
    private TestCase testCase;
    @Column(name = "component_name", nullable = false)
    private String componentName;
    @Column(name = "method_name")
    private String methodName;
    @Column(name = "covered_lines", nullable = false)
    private int coveredLines;
    @Column(name = "missed_lines", nullable = false)
    private int missedLines;
    @Column(nullable = false)
    private double ratio;

    protected TestCoverage() {
    }

    public TestCoverage(TestCase testCase, String componentName, int coveredLines, int missedLines) {
        this.id = UUID.randomUUID();
        this.testCase = testCase;
        this.componentName = componentName;
        this.coveredLines = coveredLines;
        this.missedLines = missedLines;
        int total = coveredLines + missedLines;
        this.ratio = total == 0 ? 0.0 : (double) coveredLines / total;
    }

    public UUID getId() { return id; }
    public String getComponentName() { return componentName; }
    public int getCoveredLines() { return coveredLines; }
    public int getMissedLines() { return missedLines; }
    public double getRatio() { return ratio; }
}

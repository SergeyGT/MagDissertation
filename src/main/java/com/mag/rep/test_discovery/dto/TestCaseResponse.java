package com.mag.rep.test_discovery.dto;

import java.util.UUID;

public record TestCaseResponse(
    UUID id,
    String className,
    String methodName,
    String sourcePath,
    Double coverageRatio,
    boolean coverageAvailable,
    double failureHistoryRatio
) {
}

package com.mag.rep.prioritization.model;

public record TestCandidate(
    String id,
    String className,
    String methodName,
    Double coverageRatio,
    double directDependencyRatio,
    double transitiveDependencyRatio,
    double changeScale,
    double componentCriticality,
    double failureHistoryRatio
) {
}

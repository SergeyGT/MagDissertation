package com.mag.rep.prioritization.model;

import java.util.List;

public record PrioritizedTest(
    String id,
    String className,
    String methodName,
    double priority,
    List<PrioritizationFactor> factors
) {
}

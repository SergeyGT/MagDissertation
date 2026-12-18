package com.mag.rep.test_discovery.dto;

import java.time.Instant;
import java.util.UUID;

public record CoverageJobResponse(
    UUID id,
    UUID analysisId,
    String status,
    int totalTests,
    int completedTests,
    String errorMessage,
    Instant createdAt,
    Instant updatedAt
) {
}

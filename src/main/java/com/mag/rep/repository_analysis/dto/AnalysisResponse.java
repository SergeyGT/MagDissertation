package com.mag.rep.repository_analysis.dto;

import java.time.Instant;
import java.util.UUID;

public record AnalysisResponse(
    UUID id,
    UUID projectId,
    String baseRevision,
    String targetRevision,
    String status,
    String errorMessage,
    Instant createdAt
) {
}

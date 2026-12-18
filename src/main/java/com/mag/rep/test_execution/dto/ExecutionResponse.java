package com.mag.rep.test_execution.dto;

import java.time.Instant;
import java.util.UUID;

public record ExecutionResponse(
    UUID id,
    UUID analysisId,
    String status,
    String buildTool,
    Instant startedAt,
    Instant finishedAt,
    Integer exitCode,
    String errorMessage
) {
}

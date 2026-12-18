package com.mag.rep.experiment.dto;

import java.time.Instant;
import java.util.UUID;

public record ExperimentResponse(
    UUID id,
    String name,
    UUID analysisId,
    String status,
    Instant createdAt,
    Instant finishedAt
) {
}

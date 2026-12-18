package com.mag.rep.experiment.dto;

import java.util.UUID;

public record ExperimentResultResponse(
    UUID id,
    String strategy,
    Double apfd,
    Double precision,
    Double recall,
    Long timeToFirstFailureMs,
    Long totalExecutionMs,
    Long analysisMs
) {
}

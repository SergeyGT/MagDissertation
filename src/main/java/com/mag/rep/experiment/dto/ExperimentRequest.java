package com.mag.rep.experiment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;
import java.util.Map;
import java.util.List;

public record ExperimentRequest(
    @NotNull UUID analysisId,
    @NotBlank String name,
    UUID executionId,
    Map<String, List<String>> rankedTests
) {
}

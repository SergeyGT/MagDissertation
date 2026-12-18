package com.mag.rep.test_execution.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.UUID;

public record ExecutionRequest(
    @NotNull UUID analysisId,
    @NotBlank String buildTool,
    List<String> testNames,
    Integer timeoutSeconds
) {
}

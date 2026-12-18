package com.mag.rep.repository_analysis.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record AnalysisRequest(
    @NotNull UUID projectId,
    @NotBlank String baseRevision,
    @NotBlank String targetRevision
) {
}

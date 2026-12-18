package com.mag.rep.test_execution.dto;

import java.util.UUID;

public record ExecutionResultResponse(
    UUID id,
    String testClass,
    String testMethod,
    String status,
    Long durationMs,
    String errorMessage
) {
}

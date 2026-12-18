package com.mag.rep.prioritization.dto;

import com.mag.rep.prioritization.model.PrioritizedTest;

import java.util.List;

public record PrioritizationResponse(
    String strategy,
    List<PrioritizedTest> tests
) {
}

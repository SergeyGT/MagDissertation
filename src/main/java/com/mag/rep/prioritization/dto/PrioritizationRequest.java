package com.mag.rep.prioritization.dto;

import com.mag.rep.prioritization.model.TestCandidate;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record PrioritizationRequest(
    @NotEmpty @Valid List<TestCandidate> tests,
    String strategy
) {
}

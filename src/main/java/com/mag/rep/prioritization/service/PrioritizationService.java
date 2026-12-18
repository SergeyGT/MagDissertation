package com.mag.rep.prioritization.service;

import com.mag.rep.prioritization.dto.PrioritizationRequest;
import com.mag.rep.prioritization.dto.PrioritizationResponse;
import com.mag.rep.prioritization.strategy.PrioritizationStrategy;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;

@Service
public class PrioritizationService {
    private final List<PrioritizationStrategy> strategies;

    public PrioritizationService(List<PrioritizationStrategy> strategies) {
        this.strategies = strategies;
    }

    public PrioritizationResponse prioritize(PrioritizationRequest request) {
        String requested = request.strategy() == null ? "PROPOSED_GRAPH" : request.strategy();
        String normalized = requested.toUpperCase(Locale.ROOT);
        PrioritizationStrategy strategy = strategies.stream()
            .filter(candidate -> candidate.getName().equals(normalized))
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException(
                "Unknown prioritization strategy: " + requested
            ));
        return new PrioritizationResponse(
            strategy.getName(),
            strategy.prioritize(request.tests())
        );
    }
}

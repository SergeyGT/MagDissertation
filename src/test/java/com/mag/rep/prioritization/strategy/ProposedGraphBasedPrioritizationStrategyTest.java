package com.mag.rep.prioritization.strategy;

import com.mag.rep.prioritization.model.PrioritizedTest;
import com.mag.rep.prioritization.model.TestCandidate;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProposedGraphBasedPrioritizationStrategyTest {

    private final ProposedGraphBasedPrioritizationStrategy strategy =
        new ProposedGraphBasedPrioritizationStrategy();

    @Test
    void sortsTestsByNormalizedGraphPriority() {
        TestCandidate low = candidate("A", 0.1, 0.1, 0.1, 0.1, 0.1, 0.1);
        TestCandidate high = candidate("B", 1.0, 1.0, 1.0, 1.0, 1.0, 1.0);

        List<PrioritizedTest> prioritized = strategy.prioritize(List.of(low, high));

        assertEquals("B", prioritized.get(0).id());
        assertEquals("A", prioritized.get(1).id());
        assertEquals(1.0, prioritized.get(0).priority(), 0.000001);
    }

    @Test
    void excludesNonFiniteAndOutOfRangeFactors() {
        TestCandidate candidate = candidate("A", Double.NaN, 2.0, -1.0, Double.POSITIVE_INFINITY, 0.5, 0.2);

        PrioritizedTest result = strategy.prioritize(List.of(candidate)).get(0);

        assertTrue(result.priority() >= 0.0);
        assertTrue(result.priority() <= 1.0);
    }

    @Test
    void doesNotTreatUnavailableCoverageAsMeasuredZero() {
        TestCandidate candidate = new TestCandidate(
            "A", "ExampleTest", "testA", null, 0.5, 0.5, 0.5, 0.5, 0.5
        );

        PrioritizedTest result = strategy.prioritize(List.of(candidate)).get(0);

        assertEquals(null, result.factors().get(0).value());
        assertEquals(0.5, result.priority(), 0.000001);
    }

    private TestCandidate candidate(String id, double coverage, double direct, double transitive,
                                    double change, double criticality, double history) {
        return new TestCandidate(id, "ExampleTest", "test" + id, coverage, direct,
            transitive, change, criticality, history);
    }
}

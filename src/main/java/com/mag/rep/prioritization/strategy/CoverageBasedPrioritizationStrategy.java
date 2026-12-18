package com.mag.rep.prioritization.strategy;

import com.mag.rep.prioritization.model.PrioritizationFactor;
import com.mag.rep.prioritization.model.PrioritizedTest;
import com.mag.rep.prioritization.model.TestCandidate;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

@Component
public class CoverageBasedPrioritizationStrategy implements PrioritizationStrategy {
    @Override
    public String getName() {
        return "COVERAGE";
    }

    @Override
    public List<PrioritizedTest> prioritize(List<TestCandidate> tests) {
        return tests.stream()
            .map(test -> {
                Double value = test.coverageRatio() == null
                    ? null : normalize(test.coverageRatio());
                return new PrioritizedTest(
                    test.id(), test.className(), test.methodName(),
                    value == null ? 0.0 : value,
                    List.of(new PrioritizationFactor("coverage", value, 1.0, value))
                );
            })
            .sorted(Comparator.comparing(PrioritizedTest::priority).reversed())
            .toList();
    }

    static double normalize(double value) {
        if (!Double.isFinite(value)) {
            return 0.0;
        }
        return Math.max(0.0, Math.min(1.0, value));
    }
}

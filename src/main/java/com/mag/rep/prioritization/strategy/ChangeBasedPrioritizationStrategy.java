package com.mag.rep.prioritization.strategy;

import com.mag.rep.prioritization.model.PrioritizationFactor;
import com.mag.rep.prioritization.model.PrioritizedTest;
import com.mag.rep.prioritization.model.TestCandidate;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

@Component
public class ChangeBasedPrioritizationStrategy implements PrioritizationStrategy {
    @Override
    public String getName() {
        return "CHANGE";
    }

    @Override
    public List<PrioritizedTest> prioritize(List<TestCandidate> tests) {
        return tests.stream()
            .map(test -> {
                double value = normalize(
                    0.60 * test.changeScale()
                    + 0.40 * test.componentCriticality()
                );
                return new PrioritizedTest(
                    test.id(), test.className(), test.methodName(), value,
                    List.of(
                        new PrioritizationFactor("changeScale", normalize(test.changeScale()), 0.60,
                            0.60 * normalize(test.changeScale())),
                        new PrioritizationFactor("componentCriticality", normalize(test.componentCriticality()), 0.40,
                            0.40 * normalize(test.componentCriticality()))
                    )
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

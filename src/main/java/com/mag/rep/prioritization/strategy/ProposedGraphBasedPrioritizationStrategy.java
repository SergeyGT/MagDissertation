package com.mag.rep.prioritization.strategy;

import com.mag.rep.prioritization.model.PrioritizationFactor;
import com.mag.rep.prioritization.model.PrioritizedTest;
import com.mag.rep.prioritization.model.TestCandidate;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;

@Component
public class ProposedGraphBasedPrioritizationStrategy implements PrioritizationStrategy {
    private final double coverageWeight;
    private final double directDependencyWeight;
    private final double transitiveDependencyWeight;
    private final double changeScaleWeight;
    private final double criticalityWeight;
    private final double failureHistoryWeight;

    public ProposedGraphBasedPrioritizationStrategy() {
        this(0.30, 0.20, 0.10, 0.15, 0.10, 0.15);
    }

    @Autowired
    public ProposedGraphBasedPrioritizationStrategy(Environment environment) {
        this(
            environment.getRequiredProperty("prioritization.weights.coverage", Double.class),
            environment.getRequiredProperty("prioritization.weights.directDependency", Double.class),
            environment.getRequiredProperty("prioritization.weights.transitiveDependency", Double.class),
            environment.getRequiredProperty("prioritization.weights.changeScale", Double.class),
            environment.getRequiredProperty("prioritization.weights.componentCriticality", Double.class),
            environment.getRequiredProperty("prioritization.weights.failureHistory", Double.class)
        );
    }

    public ProposedGraphBasedPrioritizationStrategy(double coverageWeight,
                                                    double directDependencyWeight,
                                                    double transitiveDependencyWeight,
                                                    double changeScaleWeight,
                                                    double criticalityWeight,
                                                    double failureHistoryWeight) {
        double sum = coverageWeight + directDependencyWeight + transitiveDependencyWeight
            + changeScaleWeight + criticalityWeight + failureHistoryWeight;
        if (sum <= 0.0 || !Double.isFinite(sum)
            || Math.abs(sum - 1.0) > 0.000001) {
            throw new IllegalArgumentException("Prioritization weights must be finite and sum to 1");
        }
        this.coverageWeight = normalizeWeight(coverageWeight);
        this.directDependencyWeight = normalizeWeight(directDependencyWeight);
        this.transitiveDependencyWeight = normalizeWeight(transitiveDependencyWeight);
        this.changeScaleWeight = normalizeWeight(changeScaleWeight);
        this.criticalityWeight = normalizeWeight(criticalityWeight);
        this.failureHistoryWeight = normalizeWeight(failureHistoryWeight);
    }

    @Override
    public String getName() {
        return "PROPOSED_GRAPH";
    }

    @Override
    public List<PrioritizedTest> prioritize(List<TestCandidate> tests) {
        return tests.stream()
            .map(test -> {
                Double coverage = test.coverageRatio() == null
                    ? null : normalize(test.coverageRatio());
                double direct = normalize(test.directDependencyRatio());
                double transitive = normalize(test.transitiveDependencyRatio());
                double change = normalize(test.changeScale());
                double criticality = normalize(test.componentCriticality());
                double history = normalize(test.failureHistoryRatio());

                double availableWeight = directDependencyWeight
                    + transitiveDependencyWeight
                    + changeScaleWeight
                    + criticalityWeight
                    + failureHistoryWeight
                    + (coverage == null ? 0.0 : coverageWeight);
                double weightedPriority = directDependencyWeight * direct
                    + transitiveDependencyWeight * transitive
                    + changeScaleWeight * change
                    + criticalityWeight * criticality
                    + failureHistoryWeight * history;
                if (coverage != null) {
                    weightedPriority += coverageWeight * coverage;
                }
                double priority = availableWeight == 0.0
                    ? 0.0 : weightedPriority / availableWeight;

                List<PrioritizationFactor> factors = List.of(
                    factor("coverage", coverage, coverageWeight, availableWeight),
                    factor("directDependency", direct, directDependencyWeight, availableWeight),
                    factor("transitiveDependency", transitive, transitiveDependencyWeight, availableWeight),
                    factor("changeScale", change, changeScaleWeight, availableWeight),
                    factor("componentCriticality", criticality, criticalityWeight, availableWeight),
                    factor("failureHistory", history, failureHistoryWeight, availableWeight)
                );
                return new PrioritizedTest(
                    test.id(), test.className(), test.methodName(), round(priority), factors
                );
            })
            .sorted(Comparator
                .comparing(PrioritizedTest::priority).reversed()
                .thenComparing(test -> test.className().toLowerCase(Locale.ROOT))
                .thenComparing(test -> test.methodName().toLowerCase(Locale.ROOT)))
            .toList();
    }

    private PrioritizationFactor factor(String name, Double value, double weight,
                                        double availableWeight) {
        if (value == null || availableWeight == 0.0) {
            return new PrioritizationFactor(name, null, 0.0, null);
        }
        double effectiveWeight = weight / availableWeight;
        return new PrioritizationFactor(
            name, round(value), round(effectiveWeight), round(value * effectiveWeight)
        );
    }

    static double normalize(double value) {
        if (!Double.isFinite(value)) {
            return 0.0;
        }
        return Math.max(0.0, Math.min(1.0, value));
    }

    private double normalizeWeight(double value) {
        if (!Double.isFinite(value) || value < 0.0) {
            throw new IllegalArgumentException("Prioritization weight must be finite and non-negative");
        }
        return value;
    }

    private double round(double value) {
        return Math.round(value * 1_000_000.0) / 1_000_000.0;
    }
}

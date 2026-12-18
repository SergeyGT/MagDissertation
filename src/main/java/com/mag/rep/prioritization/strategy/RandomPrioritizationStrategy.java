package com.mag.rep.prioritization.strategy;

import com.mag.rep.prioritization.model.PrioritizationFactor;
import com.mag.rep.prioritization.model.PrioritizedTest;
import com.mag.rep.prioritization.model.TestCandidate;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Comparator;
import java.util.List;

@Component
public class RandomPrioritizationStrategy implements PrioritizationStrategy {
    @Override
    public String getName() {
        return "RANDOM";
    }

    @Override
    public List<PrioritizedTest> prioritize(List<TestCandidate> tests) {
        return tests.stream()
            .map(test -> {
                String key = test.id() == null ? test.className() + "#" + test.methodName() : test.id();
                int stable = stableHash(key);
                double priority = (stable & 0xffff) / 65535.0;
                return new PrioritizedTest(
                    test.id(), test.className(), test.methodName(), priority,
                    List.of(new PrioritizationFactor("stableHash", priority, 1.0, priority))
                );
            })
            .sorted(Comparator.comparing(PrioritizedTest::priority).reversed())
            .toList();
    }

    private int stableHash(String value) {
        int hash = 0;
        for (byte current : value.getBytes(StandardCharsets.UTF_8)) {
            hash = 31 * hash + (current & 0xff);
        }
        return hash;
    }
}

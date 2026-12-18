package com.mag.rep.prioritization.strategy;

import com.mag.rep.prioritization.model.PrioritizedTest;
import com.mag.rep.prioritization.model.TestCandidate;

import java.util.List;

public interface PrioritizationStrategy {
    String getName();
    List<PrioritizedTest> prioritize(List<TestCandidate> tests);
}

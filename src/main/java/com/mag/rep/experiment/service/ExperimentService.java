package com.mag.rep.experiment.service;

import com.mag.rep.common.exception.ResourceNotFoundException;
import com.mag.rep.experiment.dto.ExperimentRequest;
import com.mag.rep.experiment.entity.Experiment;
import com.mag.rep.experiment.entity.ExperimentResult;
import com.mag.rep.experiment.repository.ExperimentRepository;
import com.mag.rep.experiment.repository.ExperimentResultRepository;
import com.mag.rep.repository_analysis.entity.Analysis;
import com.mag.rep.repository_analysis.repository.AnalysisRepository;
import com.mag.rep.test_execution.entity.TestExecution;
import com.mag.rep.test_execution.entity.TestExecutionResult;
import com.mag.rep.test_execution.repository.TestExecutionRepository;
import com.mag.rep.test_execution.repository.TestExecutionResultRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.*;

@Service
public class ExperimentService {
    private final AnalysisRepository analysisRepository;
    private final ExperimentRepository experimentRepository;
    private final ExperimentResultRepository experimentResultRepository;
    private final TestExecutionRepository testExecutionRepository;
    private final TestExecutionResultRepository testExecutionResultRepository;

    public ExperimentService(AnalysisRepository analysisRepository,
                             ExperimentRepository experimentRepository,
                             ExperimentResultRepository experimentResultRepository,
                             TestExecutionRepository testExecutionRepository,
                             TestExecutionResultRepository testExecutionResultRepository) {
        this.analysisRepository = analysisRepository;
        this.experimentRepository = experimentRepository;
        this.experimentResultRepository = experimentResultRepository;
        this.testExecutionRepository = testExecutionRepository;
        this.testExecutionResultRepository = testExecutionResultRepository;
    }

    @Transactional
    public Experiment create(ExperimentRequest request) {
        Analysis analysis = analysisRepository.findById(request.analysisId())
            .orElseThrow(() -> new ResourceNotFoundException("Analysis " + request.analysisId() + " was not found"));
        Experiment experiment = experimentRepository.save(new Experiment(request.name(), analysis));

        List<TestExecutionResult> failures = Collections.emptyList();
        TestExecution execution = null;
        if (request.executionId() != null) {
            execution = testExecutionRepository.findById(request.executionId()).orElse(null);
            if (execution != null) {
                failures = testExecutionResultRepository.findByExecutionId(execution.getId());
            }
        }
        long totalTime = execution != null && execution.getStartedAt() != null
            && execution.getFinishedAt() != null
            ? Duration.between(execution.getStartedAt(), execution.getFinishedAt()).toMillis()
            : failures.stream().mapToLong(result -> result.getDurationMs() == null ? 0 : result.getDurationMs()).sum();

        long firstFailure = failures.stream()
            .filter(result -> "FAILED".equals(result.getStatus()))
            .mapToLong(result -> result.getDurationMs() == null ? 0 : result.getDurationMs())
            .findFirst()
            .orElse(0);

        Set<String> failedTestIds = failures.stream()
            .filter(result -> "FAILED".equals(result.getStatus()))
            .map(result -> result.getTestClass() + "#" +
                (result.getTestMethod() == null ? "" : result.getTestMethod()))
            .collect(java.util.stream.Collectors.toSet());
        Map<String, List<String>> rankings = request.rankedTests() == null
            ? Collections.emptyMap() : request.rankedTests();

        if (rankings.isEmpty()) {
            rankings = Map.of("OBSERVED", failures.stream()
                .map(result -> result.getTestClass() + "#" +
                    (result.getTestMethod() == null ? "" : result.getTestMethod()))
                .toList());
        }

        for (Map.Entry<String, List<String>> ranking : rankings.entrySet()) {
            String strategy = ranking.getKey();
            double apfd = calculateApfd(ranking.getValue(), failedTestIds);
            int prefixSize = ranking.getValue().size();
            int relevantInPrefix = (int) ranking.getValue().stream()
                .filter(failedTestIds::contains)
                .count();
            double precision = prefixSize == 0 ? 0.0 : relevantInPrefix / (double) prefixSize;
            double recall = failedTestIds.isEmpty() ? 0.0
                : relevantInPrefix / (double) failedTestIds.size();
            experimentResultRepository.save(new ExperimentResult(
                experiment, strategy, apfd, precision, recall,
                firstFailure, totalTime,
                Duration.between(analysis.getCreatedAt(), java.time.Instant.now()).toMillis()
            ));
        }
        experiment.finish();
        return experiment;
    }

    private double calculateApfd(List<String> ranking, Set<String> failedTestIds) {
        if (ranking.isEmpty() || failedTestIds.isEmpty()) return 0.0;
        double rankSum = 0.0;
        int found = 0;
        for (int index = 0; index < ranking.size(); index++) {
            if (failedTestIds.contains(ranking.get(index))) {
                rankSum += index + 1;
                found++;
            }
        }
        if (found == 0) return 0.0;
        double apfd = 1.0 - rankSum / ((double) found * ranking.size()) + 1.0 / (2.0 * ranking.size());
        return Math.max(0.0, Math.min(1.0, apfd));
    }

    @Transactional(readOnly = true)
    public Experiment find(UUID id) {
        return experimentRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Experiment " + id + " was not found"));
    }

    @Transactional(readOnly = true)
    public List<Experiment> findAll() {
        return experimentRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<ExperimentResult> results(UUID experimentId) {
        return experimentResultRepository.findByExperimentId(experimentId);
    }
}

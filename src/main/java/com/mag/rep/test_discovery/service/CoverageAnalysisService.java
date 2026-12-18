package com.mag.rep.test_discovery.service;

import com.mag.rep.common.exception.ResourceNotFoundException;
import com.mag.rep.repository_analysis.entity.Analysis;
import com.mag.rep.repository_analysis.repository.AnalysisRepository;
import com.mag.rep.test_discovery.dto.CoverageJobResponse;
import com.mag.rep.test_discovery.entity.CoverageJob;
import com.mag.rep.test_discovery.repository.CoverageJobRepository;
import com.mag.rep.test_discovery.repository.TestCaseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.UUID;

@Service
public class CoverageAnalysisService {
    private final AnalysisRepository analysisRepository;
    private final TestCaseRepository testCaseRepository;
    private final CoverageJobRepository coverageJobRepository;
    private final CoverageJobRunner coverageJobRunner;

    public CoverageAnalysisService(AnalysisRepository analysisRepository,
                                   TestCaseRepository testCaseRepository,
                                   CoverageJobRepository coverageJobRepository,
                                   CoverageJobRunner coverageJobRunner) {
        this.analysisRepository = analysisRepository;
        this.testCaseRepository = testCaseRepository;
        this.coverageJobRepository = coverageJobRepository;
        this.coverageJobRunner = coverageJobRunner;
    }

    @Transactional
    public CoverageJobResponse start(UUID analysisId) {
        Analysis analysis = analysisRepository.findById(analysisId)
            .orElseThrow(() -> new ResourceNotFoundException("Analysis " + analysisId + " was not found"));
        int testCount = testCaseRepository.findByAnalysisId(analysisId).size();
        if (testCount == 0) {
            throw new IllegalArgumentException("Discover tests before measuring coverage");
        }

        CoverageJob job = coverageJobRepository.save(new CoverageJob(analysis, testCount));
        UUID jobId = job.getId();
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                coverageJobRunner.run(jobId);
            }
        });
        return toResponse(job);
    }

    @Transactional(readOnly = true)
    public CoverageJobResponse findLatest(UUID analysisId) {
        if (!analysisRepository.existsById(analysisId)) {
            throw new ResourceNotFoundException("Analysis " + analysisId + " was not found");
        }
        return coverageJobRepository.findTopByAnalysisIdOrderByCreatedAtDesc(analysisId)
            .map(this::toResponse)
            .orElseThrow(() -> new ResourceNotFoundException(
                "No coverage measurement has been started for analysis " + analysisId
            ));
    }

    private CoverageJobResponse toResponse(CoverageJob job) {
        return new CoverageJobResponse(
            job.getId(), job.getAnalysis().getId(), job.getStatus(),
            job.getTotalTests(), job.getCompletedTests(), job.getErrorMessage(),
            job.getCreatedAt(), job.getUpdatedAt()
        );
    }
}

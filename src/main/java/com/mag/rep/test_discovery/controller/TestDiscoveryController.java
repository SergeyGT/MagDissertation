package com.mag.rep.test_discovery.controller;

import com.mag.rep.test_discovery.dto.TestCaseResponse;
import com.mag.rep.test_discovery.dto.CoverageJobResponse;
import com.mag.rep.test_discovery.service.CoverageAnalysisService;
import com.mag.rep.test_discovery.service.TestDiscoveryService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/analysis")
public class TestDiscoveryController {
    private final TestDiscoveryService testDiscoveryService;
    private final CoverageAnalysisService coverageAnalysisService;

    public TestDiscoveryController(TestDiscoveryService testDiscoveryService,
                                  CoverageAnalysisService coverageAnalysisService) {
        this.testDiscoveryService = testDiscoveryService;
        this.coverageAnalysisService = coverageAnalysisService;
    }

    @PostMapping("/{analysisId}/tests/discover")
    public ResponseEntity<List<TestCaseResponse>> discover(@PathVariable UUID analysisId) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(testDiscoveryService.discover(analysisId));
    }

    @GetMapping("/{analysisId}/tests")
    public List<TestCaseResponse> findByAnalysis(@PathVariable UUID analysisId) {
        return testDiscoveryService.findByAnalysis(analysisId);
    }

    @PostMapping("/{analysisId}/tests/coverage")
    public ResponseEntity<CoverageJobResponse> measureCoverage(@PathVariable UUID analysisId) {
        return ResponseEntity.status(HttpStatus.ACCEPTED)
            .body(coverageAnalysisService.start(analysisId));
    }

    @GetMapping("/{analysisId}/tests/coverage")
    public CoverageJobResponse coverageStatus(@PathVariable UUID analysisId) {
        return coverageAnalysisService.findLatest(analysisId);
    }
}

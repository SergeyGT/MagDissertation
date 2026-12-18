package com.mag.rep.repository_analysis.controller;

import com.mag.rep.repository_analysis.dto.AnalysisRequest;
import com.mag.rep.repository_analysis.dto.AnalysisResponse;
import com.mag.rep.repository_analysis.service.RepositoryAnalysisService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/analysis")
public class AnalysisController {
    private final RepositoryAnalysisService repositoryAnalysisService;

    public AnalysisController(RepositoryAnalysisService repositoryAnalysisService) {
        this.repositoryAnalysisService = repositoryAnalysisService;
    }

    @PostMapping
    public ResponseEntity<AnalysisResponse> create(@Valid @RequestBody AnalysisRequest request) {
        return ResponseEntity.status(HttpStatus.ACCEPTED)
            .body(repositoryAnalysisService.createAndQueue(request));
    }

    @GetMapping
    public Page<AnalysisResponse> findAll(Pageable pageable) {
        return repositoryAnalysisService.findAll(pageable);
    }

    @GetMapping("/{analysisId}")
    public AnalysisResponse findById(@PathVariable UUID analysisId) {
        return repositoryAnalysisService.find(analysisId);
    }
}

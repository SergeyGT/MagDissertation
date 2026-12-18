package com.mag.rep.project.controller;

import com.mag.rep.project.dto.ProjectRequest;
import com.mag.rep.project.dto.ProjectResponse;
import com.mag.rep.project.service.ProjectService;
import com.mag.rep.repository_analysis.model.CommitSummary;
import com.mag.rep.repository_analysis.service.RepositoryAnalysisService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/projects")
public class ProjectController {
    private final ProjectService projectService;
    private final RepositoryAnalysisService repositoryAnalysisService;

    public ProjectController(ProjectService projectService,
                             RepositoryAnalysisService repositoryAnalysisService) {
        this.projectService = projectService;
        this.repositoryAnalysisService = repositoryAnalysisService;
    }

    @PostMapping
    public ResponseEntity<ProjectResponse> create(@Valid @RequestBody ProjectRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(projectService.create(request));
    }

    @GetMapping
    public Page<ProjectResponse> findAll(Pageable pageable) {
        return projectService.findAll(pageable);
    }

    @GetMapping("/{projectId}")
    public ProjectResponse findById(@PathVariable UUID projectId) {
        return projectService.findById(projectId);
    }

    @PutMapping("/{projectId}")
    public ProjectResponse update(@PathVariable UUID projectId,
                                  @Valid @RequestBody ProjectRequest request) {
        return projectService.update(projectId, request);
    }

    @DeleteMapping("/{projectId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID projectId) {
        projectService.delete(projectId);
    }

    @GetMapping("/{projectId}/commits")
    public java.util.List<CommitSummary> commits(@PathVariable UUID projectId,
                                                  @RequestParam(defaultValue = "30") int limit) {
        return repositoryAnalysisService.history(projectId, limit);
    }
}

package com.mag.rep.dependency_graph.controller;

import com.mag.rep.dependency_graph.dto.GraphResponse;
import com.mag.rep.dependency_graph.service.DependencyGraphService;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/analysis")
public class DependencyGraphController {
    private final DependencyGraphService dependencyGraphService;

    public DependencyGraphController(DependencyGraphService dependencyGraphService) {
        this.dependencyGraphService = dependencyGraphService;
    }

    @PostMapping("/{analysisId}/dependencies/build")
    public GraphResponse build(@PathVariable UUID analysisId) {
        return dependencyGraphService.build(analysisId);
    }

    @GetMapping("/{analysisId}/dependencies")
    public GraphResponse find(@PathVariable UUID analysisId) {
        return dependencyGraphService.find(analysisId);
    }
}

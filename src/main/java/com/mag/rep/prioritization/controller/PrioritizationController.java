package com.mag.rep.prioritization.controller;

import com.mag.rep.prioritization.dto.PrioritizationRequest;
import com.mag.rep.prioritization.dto.PrioritizationResponse;
import com.mag.rep.prioritization.service.PrioritizationService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/prioritization")
public class PrioritizationController {
    private final PrioritizationService prioritizationService;

    public PrioritizationController(PrioritizationService prioritizationService) {
        this.prioritizationService = prioritizationService;
    }

    @PostMapping
    public PrioritizationResponse prioritize(@Valid @RequestBody PrioritizationRequest request) {
        return prioritizationService.prioritize(request);
    }
}

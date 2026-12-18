package com.mag.rep.test_execution.controller;

import com.mag.rep.test_execution.dto.ExecutionRequest;
import com.mag.rep.test_execution.dto.ExecutionResponse;
import com.mag.rep.test_execution.dto.ExecutionResultResponse;
import com.mag.rep.test_execution.repository.TestExecutionResultRepository;
import com.mag.rep.test_execution.service.TestExecutionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/executions")
public class TestExecutionController {
    private final TestExecutionService testExecutionService;
    private final TestExecutionResultRepository testExecutionResultRepository;

    public TestExecutionController(TestExecutionService testExecutionService,
                                   TestExecutionResultRepository testExecutionResultRepository) {
        this.testExecutionService = testExecutionService;
        this.testExecutionResultRepository = testExecutionResultRepository;
    }

    @PostMapping
    public ResponseEntity<ExecutionResponse> create(@Valid @RequestBody ExecutionRequest request) {
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(testExecutionService.create(request));
    }

    @GetMapping
    public java.util.List<ExecutionResponse> findAll() {
        return testExecutionService.findAll();
    }

    @GetMapping("/{executionId}")
    public ExecutionResponse find(@PathVariable UUID executionId) {
        return testExecutionService.find(executionId);
    }

    @GetMapping("/{executionId}/results")
    public java.util.List<ExecutionResultResponse> results(
        @PathVariable UUID executionId) {
        return testExecutionResultRepository.findByExecutionId(executionId).stream()
            .map(result -> new ExecutionResultResponse(
                result.getId(), result.getTestClass(), result.getTestMethod(),
                result.getStatus(), result.getDurationMs(), result.getErrorMessage()
            ))
            .toList();
    }
}

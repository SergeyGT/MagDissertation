package com.mag.rep.change_analysis.controller;

import com.mag.rep.change_analysis.dto.CodeChangeResponse;
import com.mag.rep.change_analysis.repository.CodeChangeRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/analysis")
public class ChangeController {
    private final CodeChangeRepository codeChangeRepository;

    public ChangeController(CodeChangeRepository codeChangeRepository) {
        this.codeChangeRepository = codeChangeRepository;
    }

    @GetMapping("/{analysisId}/changes")
    public List<CodeChangeResponse> changes(@PathVariable UUID analysisId) {
        return codeChangeRepository.findByAnalysisId(analysisId).stream()
            .map(change -> new CodeChangeResponse(
                change.getId(), change.getFilePath(), change.getChangeType(),
                change.getAddedLines(), change.getDeletedLines(),
                change.getChangedMethods(), change.getChangedClasses(),
                change.getChangedLines() == null || change.getChangedLines().isBlank()
                    ? List.of()
                    : java.util.Arrays.stream(change.getChangedLines().split(","))
                        .map(Integer::parseInt)
                        .toList()
            ))
            .toList();
    }
}

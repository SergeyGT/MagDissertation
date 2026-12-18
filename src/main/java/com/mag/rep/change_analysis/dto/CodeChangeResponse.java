package com.mag.rep.change_analysis.dto;

import java.util.UUID;

public record CodeChangeResponse(
    UUID id,
    String filePath,
    String changeType,
    int addedLines,
    int deletedLines,
    String changedMethods,
    String changedClasses,
    java.util.List<Integer> changedLines
) {
}

package com.mag.rep.repository_analysis.service;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

class UnifiedDiffLineParserTest {
    @Test
    void tracksAddedLinesUsingTargetRevisionLineNumbers() {
        String patch = """
            diff --git a/Calculator.java b/Calculator.java
            --- a/Calculator.java
            +++ b/Calculator.java
            @@ -1,3 +1,4 @@
             class Calculator {
            +    int add(int left, int right) { return left + right; }
                 int subtract(int left, int right) { return left - right; }
             }
            """;

        UnifiedDiffLineParser.DiffStats result = new UnifiedDiffLineParser().parse(patch);

        assertEquals(1, result.addedLines());
        assertEquals(0, result.deletedLines());
        assertEquals(Set.of(2), result.changedLineNumbers());
    }

    @Test
    void countsDeletionsWithoutTreatingThemAsChangedTargetLines() {
        String patch = """
            @@ -4,2 +4 @@
            -    int oldMethod() { return 1; }
                 int currentMethod() { return 2; }
            """;

        UnifiedDiffLineParser.DiffStats result = new UnifiedDiffLineParser().parse(patch);

        assertEquals(0, result.addedLines());
        assertEquals(1, result.deletedLines());
        assertEquals(Set.of(), result.changedLineNumbers());
    }
}

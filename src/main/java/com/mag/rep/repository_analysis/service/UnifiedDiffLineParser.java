package com.mag.rep.repository_analysis.service;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

@Component
public class UnifiedDiffLineParser {
    private static final Pattern HUNK_HEADER =
        Pattern.compile("^@@ -\\d+(?:,\\d+)? \\+(\\d+)(?:,\\d+)? @@.*$");

    public DiffStats parse(String patch) {
        int added = 0;
        int deleted = 0;
        int targetLine = -1;
        Set<Integer> changedLineNumbers = new LinkedHashSet<>();
        for (String line : patch.split("\\R")) {
            Matcher hunk = HUNK_HEADER.matcher(line);
            if (hunk.matches()) {
                targetLine = Integer.parseInt(hunk.group(1));
            } else if (line.startsWith("+") && !line.startsWith("+++")) {
                added++;
                if (targetLine >= 0) {
                    changedLineNumbers.add(targetLine++);
                }
            } else if (line.startsWith("-") && !line.startsWith("---")) {
                deleted++;
            } else if (line.startsWith(" ") && targetLine >= 0) {
                targetLine++;
            }
        }
        return new DiffStats(added, deleted, changedLineNumbers);
    }

    public record DiffStats(int addedLines, int deletedLines, Set<Integer> changedLineNumbers) {
    }
}

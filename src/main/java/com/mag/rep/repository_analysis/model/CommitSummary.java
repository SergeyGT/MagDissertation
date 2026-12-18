package com.mag.rep.repository_analysis.model;

import java.time.Instant;

public record CommitSummary(
    String id,
    String shortId,
    String subject,
    String author,
    Instant timestamp
) {
}

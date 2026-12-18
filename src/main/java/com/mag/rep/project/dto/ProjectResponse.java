package com.mag.rep.project.dto;

import java.time.Instant;
import java.util.UUID;

public record ProjectResponse(
    UUID id,
    String name,
    String description,
    String repositoryUrl,
    String defaultBranch,
    Instant createdAt,
    Instant updatedAt
) {
}

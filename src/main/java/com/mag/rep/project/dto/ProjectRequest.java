package com.mag.rep.project.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ProjectRequest(
    @NotBlank @Size(max = 200) String name,
    @Size(max = 2000) String description,
    @Size(max = 1000) String repositoryUrl,
    @Size(max = 200) String defaultBranch
) {
}

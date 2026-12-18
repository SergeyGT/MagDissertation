package com.mag.rep.project.mapper;

import com.mag.rep.project.dto.ProjectResponse;
import com.mag.rep.project.entity.Project;
import org.springframework.stereotype.Component;

@Component
public class ProjectMapperComponent implements ProjectMapper {
    @Override
    public ProjectResponse toResponse(Project project) {
        if (project == null) {
            return null;
        }
        return new ProjectResponse(
            project.getId(),
            project.getName(),
            project.getDescription(),
            project.getRepositoryUrl(),
            project.getDefaultBranch(),
            project.getCreatedAt(),
            project.getUpdatedAt()
        );
    }
}

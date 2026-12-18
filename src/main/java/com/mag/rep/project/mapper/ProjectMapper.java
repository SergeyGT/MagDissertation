package com.mag.rep.project.mapper;

import com.mag.rep.project.dto.ProjectResponse;
import com.mag.rep.project.entity.Project;
import org.mapstruct.Mapper;

@Mapper(componentModel = "default")
public interface ProjectMapper {
    ProjectResponse toResponse(Project project);
}

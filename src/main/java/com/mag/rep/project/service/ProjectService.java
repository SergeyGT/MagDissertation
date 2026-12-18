package com.mag.rep.project.service;

import com.mag.rep.common.exception.ResourceNotFoundException;
import com.mag.rep.project.dto.ProjectRequest;
import com.mag.rep.project.dto.ProjectResponse;
import com.mag.rep.project.entity.Project;
import com.mag.rep.project.mapper.ProjectMapper;
import com.mag.rep.project.repository.ProjectRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class ProjectService {
    private final ProjectRepository projectRepository;
    private final ProjectMapper projectMapper;

    public ProjectService(ProjectRepository projectRepository, ProjectMapper projectMapper) {
        this.projectRepository = projectRepository;
        this.projectMapper = projectMapper;
    }

    @Transactional
    public ProjectResponse create(ProjectRequest request) {
        String branch = request.defaultBranch() == null || request.defaultBranch().isBlank()
            ? "main" : request.defaultBranch();
        Project project = new Project(
            UUID.randomUUID(), request.name(), request.description(),
            request.repositoryUrl(), branch
        );
        return projectMapper.toResponse(projectRepository.save(project));
    }

    @Transactional(readOnly = true)
    public Page<ProjectResponse> findAll(Pageable pageable) {
        return projectRepository.findAll(pageable).map(projectMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public ProjectResponse findById(UUID id) {
        return projectMapper.toResponse(findEntity(id));
    }

    @Transactional
    public ProjectResponse update(UUID id, ProjectRequest request) {
        Project project = findEntity(id);
        String branch = request.defaultBranch() == null || request.defaultBranch().isBlank()
            ? "main" : request.defaultBranch();
        project.update(request.name(), request.description(), request.repositoryUrl(), branch);
        return projectMapper.toResponse(projectRepository.save(project));
    }

    @Transactional
    public void delete(UUID id) {
        Project project = findEntity(id);
        projectRepository.delete(project);
    }

    private Project findEntity(UUID id) {
        return projectRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Project " + id + " was not found"));
    }
}

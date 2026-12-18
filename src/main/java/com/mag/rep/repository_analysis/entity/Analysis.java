package com.mag.rep.repository_analysis.entity;

import com.mag.rep.project.entity.Project;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "analyses")
public class Analysis {
    @Id
    private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "project_id")
    private Project project;
    @Column(name = "base_revision", nullable = false)
    private String baseRevision;
    @Column(name = "target_revision", nullable = false)
    private String targetRevision;
    @Column(nullable = false)
    private String status;
    @Column(name = "error_message")
    private String errorMessage;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected Analysis() {
    }

    public Analysis(UUID id, Project project, String baseRevision, String targetRevision) {
        this.id = id;
        this.project = project;
        this.baseRevision = baseRevision;
        this.targetRevision = targetRevision;
        this.status = "QUEUED";
        this.createdAt = Instant.now();
    }

    public UUID getId() { return id; }
    public Project getProject() { return project; }
    public String getBaseRevision() { return baseRevision; }
    public String getTargetRevision() { return targetRevision; }
    public String getStatus() { return status; }
    public String getErrorMessage() { return errorMessage; }
    public Instant getCreatedAt() { return createdAt; }

    public void setStatus(String status) { this.status = status; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
}

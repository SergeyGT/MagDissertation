package com.mag.rep.repository_analysis.service;

import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.mag.rep.change_analysis.entity.CodeChange;
import com.mag.rep.change_analysis.repository.CodeChangeRepository;
import com.mag.rep.common.exception.ResourceNotFoundException;
import com.mag.rep.project.entity.Project;
import com.mag.rep.project.repository.ProjectRepository;
import com.mag.rep.repository_analysis.dto.AnalysisRequest;
import com.mag.rep.repository_analysis.dto.AnalysisResponse;
import com.mag.rep.repository_analysis.entity.Analysis;
import com.mag.rep.repository_analysis.model.CommitSummary;
import com.mag.rep.repository_analysis.repository.AnalysisRepository;
import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.diff.DiffEntry;
import org.eclipse.jgit.diff.DiffFormatter;
import org.eclipse.jgit.lib.ObjectReader;
import org.eclipse.jgit.lib.ObjectId;
import org.eclipse.jgit.revwalk.RevCommit;
import org.eclipse.jgit.revwalk.RevWalk;
import org.eclipse.jgit.treewalk.CanonicalTreeParser;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class RepositoryAnalysisService {
    private final ProjectRepository projectRepository;
    private final AnalysisRepository analysisRepository;
    private final CodeChangeRepository codeChangeRepository;
    private final UnifiedDiffLineParser unifiedDiffLineParser;

    public RepositoryAnalysisService(ProjectRepository projectRepository,
                                     AnalysisRepository analysisRepository,
                                     CodeChangeRepository codeChangeRepository,
                                     UnifiedDiffLineParser unifiedDiffLineParser) {
        this.projectRepository = projectRepository;
        this.analysisRepository = analysisRepository;
        this.codeChangeRepository = codeChangeRepository;
        this.unifiedDiffLineParser = unifiedDiffLineParser;
    }

    @Transactional
    public AnalysisResponse createAndQueue(AnalysisRequest request) {
        Project project = projectRepository.findById(request.projectId())
            .orElseThrow(() -> new ResourceNotFoundException("Project " + request.projectId() + " was not found"));
        if (project.getRepositoryUrl() == null || project.getRepositoryUrl().isBlank()) {
            throw new IllegalArgumentException("Project has no Git repository URL");
        }
        Analysis analysis = new Analysis(
            UUID.randomUUID(), project, request.baseRevision(), request.targetRevision()
        );
        analysis = analysisRepository.save(analysis);
        runAnalysis(analysis.getId());
        return toResponse(analysis);
    }

    @Async("analysisExecutor")
    @Transactional
    public void runAnalysis(UUID analysisId) {
        Analysis analysis = analysisRepository.findById(analysisId)
            .orElseThrow(() -> new ResourceNotFoundException("Analysis " + analysisId + " was not found"));
        analysis.setStatus("RUNNING");
        try {
            Project project = analysis.getProject();
            Path workspace = cloneOrOpen(project.getRepositoryUrl(), project.getId());
            try (Git git = Git.open(workspace.toFile())) {
                git.fetch().setRemoveDeletedRefs(true).call();
                git.checkout().setName(analysis.getTargetRevision()).setCreateBranch(false).call();
                ObjectId baseId = git.getRepository().resolve(analysis.getBaseRevision());
                ObjectId targetId = git.getRepository().resolve(analysis.getTargetRevision());
                if (baseId == null || targetId == null) {
                    throw new IllegalArgumentException("One or both revisions could not be resolved");
                }
                RevCommit base;
                RevCommit target;
                try (RevWalk revWalk = new RevWalk(git.getRepository())) {
                    base = revWalk.parseCommit(baseId);
                    target = revWalk.parseCommit(targetId);
                }
                List<CodeChange> changes = analyzeDiff(git, analysis, base, target);
                codeChangeRepository.saveAll(changes);
                analysis.setStatus("COMPLETED");
            }
        } catch (Exception exception) {
            analysis.setStatus("FAILED");
            analysis.setErrorMessage(exception.getClass().getSimpleName() + ": " + exception.getMessage());
        }
    }

    private Path cloneOrOpen(String remoteUrl, UUID projectId) throws Exception {
        validateRemoteUrl(remoteUrl);
        Path root = Path.of(System.getProperty("java.io.tmpdir"), "test-prioritization", projectId.toString());
        Files.createDirectories(root);
        if (Files.exists(root.resolve(".git"))) {
            try (Git git = Git.open(root.toFile())) {
                git.fetch().setRemoveDeletedRefs(true).call();
            }
            return root;
        }
        Files.createDirectories(root);
        try (Git git = Git.cloneRepository()
            .setURI(remoteUrl)
            .setDirectory(root.toFile())
            .setCloneAllBranches(true)
            .call()) {
            return root;
        }
    }

    private void validateRemoteUrl(String remoteUrl) {
        if (!remoteUrl.matches("(?i)^https?://[^\\s]+$|^git@[^\\s]+$|^ssh://[^\\s]+$")) {
            throw new IllegalArgumentException("Unsupported repository URL");
        }
    }

    private List<CodeChange> analyzeDiff(Git git, Analysis analysis,
                                         RevCommit base, RevCommit target) throws Exception {
        List<CodeChange> result = new ArrayList<>();
        try (ObjectReader reader = git.getRepository().newObjectReader();
             RevWalk revWalk = new RevWalk(git.getRepository())) {
            CanonicalTreeParser oldTree = new CanonicalTreeParser();
            oldTree.reset(reader, base.getTree());
            CanonicalTreeParser newTree = new CanonicalTreeParser();
            newTree.reset(reader, target.getTree());

            List<DiffEntry> entries = git.diff()
                .setOldTree(oldTree)
                .setNewTree(newTree)
                .call();

            for (DiffEntry entry : entries) {
                DiffFormatter formatter = new DiffFormatter(new ByteArrayOutputStream());
                formatter.setRepository(git.getRepository());
                formatter.format(entry);
                formatter.close();

                String path = entry.getChangeType() == DiffEntry.ChangeType.DELETE
                    ? entry.getOldPath() : entry.getNewPath();
                UnifiedDiffLineParser.DiffStats fileStats = readDiffStats(git, entry);
                String changedMethods = "";
                String changedClasses = "";

                if (path.endsWith(".java")) {
                    Path source = Path.of(git.getRepository().getWorkTree().getAbsolutePath(), path);
                    if (Files.isRegularFile(source)) {
                        CompilationUnit unit = StaticJavaParser.parse(source);
                        changedClasses = unit.findAll(ClassOrInterfaceDeclaration.class).stream()
                            .map(ClassOrInterfaceDeclaration::getNameAsString)
                            .distinct()
                            .reduce((left, right) -> left + "," + right)
                            .orElse("");
                        changedMethods = unit.findAll(MethodDeclaration.class).stream()
                            .map(MethodDeclaration::getNameAsString)
                            .distinct()
                            .reduce((left, right) -> left + "," + right)
                            .orElse("");
                    }
                }
                result.add(new CodeChange(
                    analysis, path, entry.getChangeType().name(),
                    fileStats.addedLines(), fileStats.deletedLines(),
                    changedMethods, changedClasses,
                    fileStats.changedLineNumbers().stream()
                        .map(String::valueOf)
                        .reduce((left, right) -> left + "," + right)
                        .orElse("")
                ));
            }
        }
        return result;
    }

    private UnifiedDiffLineParser.DiffStats readDiffStats(Git git, DiffEntry entry) throws Exception {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try (DiffFormatter formatter = new DiffFormatter(output)) {
            formatter.setRepository(git.getRepository());
            formatter.format(entry);
        }
        return unifiedDiffLineParser.parse(output.toString(java.nio.charset.StandardCharsets.UTF_8));
    }

    @Transactional(readOnly = true)
    public List<CommitSummary> history(UUID projectId, int limit) {
        Project project = projectRepository.findById(projectId)
            .orElseThrow(() -> new ResourceNotFoundException("Project " + projectId + " was not found"));
        if (project.getRepositoryUrl() == null || project.getRepositoryUrl().isBlank()) {
            return List.of();
        }
        try {
            Path workspace = cloneOrOpen(project.getRepositoryUrl(), projectId);
            try (Git git = Git.open(workspace.toFile())) {
                Iterable<RevCommit> commits = git.log().setMaxCount(Math.max(1, Math.min(limit, 100))).call();
                List<CommitSummary> result = new ArrayList<>();
                for (RevCommit commit : commits) {
                    result.add(new CommitSummary(
                        commit.name(),
                        commit.abbreviate(8).name(),
                        commit.getShortMessage(),
                        commit.getAuthorIdent().getName(),
                        Instant.ofEpochSecond(commit.getCommitTime())
                    ));
                }
                return result;
            }
        } catch (Exception exception) {
            throw new IllegalArgumentException("Unable to read repository history: " + exception.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public AnalysisResponse find(UUID id) {
        Analysis analysis = analysisRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Analysis " + id + " was not found"));
        return toResponse(analysis);
    }

    @Transactional(readOnly = true)
    public Page<AnalysisResponse> findAll(Pageable pageable) {
        return analysisRepository.findAll(pageable).map(this::toResponse);
    }

    private AnalysisResponse toResponse(Analysis analysis) {
        return new AnalysisResponse(
            analysis.getId(), analysis.getProject().getId(),
            analysis.getBaseRevision(), analysis.getTargetRevision(),
            analysis.getStatus(), analysis.getErrorMessage(), analysis.getCreatedAt()
        );
    }
}

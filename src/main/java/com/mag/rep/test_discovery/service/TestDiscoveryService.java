package com.mag.rep.test_discovery.service;

import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.mag.rep.common.exception.ResourceNotFoundException;
import com.mag.rep.repository_analysis.entity.Analysis;
import com.mag.rep.repository_analysis.repository.AnalysisRepository;
import com.mag.rep.test_discovery.entity.TestCase;
import com.mag.rep.test_discovery.dto.TestCaseResponse;
import com.mag.rep.test_discovery.repository.TestCaseRepository;
import org.eclipse.jgit.api.Git;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

@Service
public class TestDiscoveryService {
    private final AnalysisRepository analysisRepository;
    private final TestCaseRepository testCaseRepository;

    public TestDiscoveryService(AnalysisRepository analysisRepository,
                                TestCaseRepository testCaseRepository) {
        this.analysisRepository = analysisRepository;
        this.testCaseRepository = testCaseRepository;
    }

    @Transactional
    public List<TestCaseResponse> discover(UUID analysisId) {
        Analysis analysis = analysisRepository.findById(analysisId)
            .orElseThrow(() -> new ResourceNotFoundException("Analysis " + analysisId + " was not found"));
        Path workspace = Path.of(System.getProperty("java.io.tmpdir"), "test-prioritization",
            analysis.getProject().getId().toString());
        if (!Files.isDirectory(workspace)) {
            throw new IllegalStateException("Repository workspace is not available");
        }

        testCaseRepository.deleteByAnalysisId(analysisId);
        List<TestCase> result = new ArrayList<>();
        try (Stream<Path> files = Files.walk(workspace)) {
            files.filter(path -> path.toString().endsWith(".java"))
                .filter(path -> path.toString().contains("src/test"))
                .forEach(path -> parseTestFile(path, workspace, analysis, result));
        } catch (Exception exception) {
            throw new IllegalStateException("Unable to scan test sources: " + exception.getMessage(), exception);
        }
        testCaseRepository.saveAll(result);
        return result.stream().map(this::toResponse).toList();
    }

    private void parseTestFile(Path path, Path workspace, Analysis analysis,
                               List<TestCase> result) {
        try {
            CompilationUnit unit = StaticJavaParser.parse(path);
            String packageName = unit.getPackageDeclaration()
                .map(p -> p.getNameAsString() + ".")
                .orElse("");
            for (ClassOrInterfaceDeclaration testClass : unit.findAll(ClassOrInterfaceDeclaration.class)) {
                String className = packageName + testClass.getNameAsString();
                boolean likelyTest = testClass.getAnnotations().stream()
                    .anyMatch(annotation -> annotation.getNameAsString().contains("RunWith"))
                    || testClass.toString().contains("@Test")
                    || testClass.getMethods().stream()
                        .anyMatch(method -> method.getAnnotations().stream()
                            .anyMatch(annotation -> annotation.getNameAsString().equals("Test")));

                if (!likelyTest) continue;
                for (MethodDeclaration method : testClass.findAll(MethodDeclaration.class)) {
                    boolean junitMethod = method.getAnnotations().stream()
                        .anyMatch(annotation -> annotation.getNameAsString().equals("Test")
                            || annotation.getNameAsString().equals("ParameterizedTest"));
                    if (!junitMethod) continue;
                    TestCase testCase = new TestCase(
                        analysis.getProject(), analysis, className, method.getNameAsString(),
                        workspace.relativize(path).toString().replace('\\', '/')
                    );
                    result.add(testCase);
                }
            }
        } catch (Exception exception) {
            throw new IllegalStateException("Unable to parse test source " + path + ": " + exception.getMessage(), exception);
        }
    }

    @Transactional(readOnly = true)
    public List<TestCaseResponse> findByAnalysis(UUID analysisId) {
        return testCaseRepository.findByAnalysisId(analysisId).stream()
            .map(this::toResponse)
            .toList();
    }

    private TestCaseResponse toResponse(TestCase testCase) {
        return new TestCaseResponse(
            testCase.getId(), testCase.getClassName(), testCase.getMethodName(),
            testCase.getSourcePath(),
            testCase.getCoverageRatio(),
            testCase.getCoverageRatio() != null,
            testCase.getFailureHistoryRatio() == null ? 0.0 : testCase.getFailureHistoryRatio()
        );
    }
}

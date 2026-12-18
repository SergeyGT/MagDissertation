package com.mag.rep.test_execution.service;

import com.mag.rep.common.exception.ResourceNotFoundException;
import com.mag.rep.repository_analysis.entity.Analysis;
import com.mag.rep.repository_analysis.repository.AnalysisRepository;
import com.mag.rep.test_execution.dto.ExecutionRequest;
import com.mag.rep.test_execution.dto.ExecutionResponse;
import com.mag.rep.test_execution.entity.TestExecution;
import com.mag.rep.test_execution.entity.TestExecutionResult;
import com.mag.rep.test_execution.repository.TestExecutionRepository;
import com.mag.rep.test_execution.repository.TestExecutionResultRepository;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

@Service
public class TestExecutionService {
    private final AnalysisRepository analysisRepository;
    private final TestExecutionRepository testExecutionRepository;
    private final TestExecutionResultRepository testExecutionResultRepository;

    public TestExecutionService(AnalysisRepository analysisRepository,
                                TestExecutionRepository testExecutionRepository,
                                TestExecutionResultRepository testExecutionResultRepository) {
        this.analysisRepository = analysisRepository;
        this.testExecutionRepository = testExecutionRepository;
        this.testExecutionResultRepository = testExecutionResultRepository;
    }

    @Transactional
    public ExecutionResponse create(ExecutionRequest request) {
        Analysis analysis = analysisRepository.findById(request.analysisId())
            .orElseThrow(() -> new ResourceNotFoundException("Analysis " + request.analysisId() + " was not found"));
        String buildTool = request.buildTool().toUpperCase();
        if (!buildTool.equals("MAVEN") && !buildTool.equals("GRADLE")) {
            throw new IllegalArgumentException("Build tool must be MAVEN or GRADLE");
        }
        TestExecution execution = testExecutionRepository.save(new TestExecution(analysis, buildTool));
        run(execution.getId(), request.testNames(), request.timeoutSeconds());
        return toResponse(execution);
    }

    @Async("testExecutionExecutor")
    @Transactional
    public void run(UUID executionId, List<String> testNames, Integer timeoutSeconds) {
        TestExecution execution = testExecutionRepository.findById(executionId)
            .orElseThrow(() -> new ResourceNotFoundException("Execution " + executionId + " was not found"));
        execution.running();
        try {
            Analysis analysis = execution.getAnalysis();
            if (analysis == null) {
                throw new IllegalStateException("Execution has no associated analysis");
            }
            Path workspace = Path.of(System.getProperty("java.io.tmpdir"), "test-prioritization",
                analysis.getProject().getId().toString());
            if (!Files.isDirectory(workspace)) {
                throw new IllegalStateException("Repository workspace is not available");
            }
            List<String> command = buildCommand(execution.getBuildTool(), testNames);
            ProcessBuilder builder = new ProcessBuilder(command);
            builder.directory(workspace.toFile());
            builder.redirectErrorStream(true);
            Process process = builder.start();
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            process.getInputStream().transferTo(output);
            int timeout = timeoutSeconds == null
                ? 600 : Math.max(30, Math.min(timeoutSeconds, 1800));
            boolean finished = process.waitFor(timeout, TimeUnit.SECONDS);
            if (!finished) {
                process.destroy();
                if (!process.waitFor(5, TimeUnit.SECONDS)) process.destroyForcibly();
                execution.fail("Test execution exceeded " + timeout + " seconds");
                return;
            }
            execution.finish(process.exitValue(), output.toString(StandardCharsets.UTF_8));
            parseSurefireResults(workspace, execution);
        } catch (Exception exception) {
            execution.fail(exception.getClass().getSimpleName() + ": " + exception.getMessage());
        }
    }

    private List<String> buildCommand(String buildTool, List<String> testNames) {
        List<String> command = new ArrayList<>();
        if ("MAVEN".equals(buildTool)) {
            command.add(Files.exists(Path.of(System.getenv("WINDIR") == null ? "mvnw.cmd" : "mvnw.cmd"))
                ? "mvnw.cmd" : "mvn");
            command.add("-B");
            command.add("test");
            if (testNames != null && !testNames.isEmpty()) {
                for (String testName : testNames) {
                    if (!isSafeTestName(testName)) {
                        throw new IllegalArgumentException("Unsafe test name: " + testName);
                    }
                }
                command.add("-Dtest=" + String.join(",", testNames));
            }
        } else {
            command.add(Files.exists(Path.of("gradlew.bat")) ? "gradlew.bat" : "gradle");
            command.add("test");
            if (testNames != null && !testNames.isEmpty()) {
                for (String testName : testNames) {
                    if (!isSafeTestName(testName)) {
                        throw new IllegalArgumentException("Unsafe test name: " + testName);
                    }
                }
                command.add("--tests");
                command.addAll(testNames);
            }
        }
        return command;
    }

    private boolean isSafeTestName(String testName) {
        return testName != null
            && Pattern.matches("[A-Za-z0-9_.$*]+", testName)
            && testName.length() <= 500;
    }

    private void parseSurefireResults(Path workspace, TestExecution execution) throws Exception {
        Path reports = workspace.resolve("target/surefire-reports");
        if (!Files.isDirectory(reports)) return;
        try (var paths = Files.list(reports)) {
            for (Path report : paths.filter(path -> path.getFileName().toString().startsWith("TEST-")
                && path.toString().endsWith(".xml")).toList()) {
                var document = javax.xml.parsers.DocumentBuilderFactory.newInstance()
                    .newDocumentBuilder()
                    .parse(report.toFile());
                org.w3c.dom.Element suite = document.getDocumentElement();
                String testClass = suite.getAttribute("name");
                long duration = Math.round(
                    Double.parseDouble(suite.getAttribute("time").isBlank()
                        ? "0" : suite.getAttribute("time")) * 1000
                );
                var cases = document.getElementsByTagName("testcase");
                for (int index = 0; index < cases.getLength(); index++) {
                    org.w3c.dom.Element testCase = (org.w3c.dom.Element) cases.item(index);
                    boolean failed = testCase.getElementsByTagName("failure").getLength() > 0
                        || testCase.getElementsByTagName("error").getLength() > 0;
                    String status = failed ? "FAILED" : "PASSED";
                    double seconds = testCase.getAttribute("time").isBlank()
                        ? 0 : Double.parseDouble(testCase.getAttribute("time"));
                    testExecutionResultRepository.save(new TestExecutionResult(
                        execution, testClass, testCase.getAttribute("name"), status,
                        Math.round(seconds * 1000), null
                    ));
                }
            }
        }
    }

    @Transactional(readOnly = true)
    public ExecutionResponse find(UUID id) {
        TestExecution execution = testExecutionRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Execution " + id + " was not found"));
        return toResponse(execution);
    }

    @Transactional(readOnly = true)
    public java.util.List<ExecutionResponse> findAll() {
        return testExecutionRepository.findAll().stream()
            .map(this::toResponse)
            .toList();
    }

    private ExecutionResponse toResponse(TestExecution execution) {
        return new ExecutionResponse(
            execution.getId(), execution.getAnalysis().getId(),
            execution.getStatus(), execution.getBuildTool(),
            execution.getStartedAt(), execution.getFinishedAt(),
            execution.getExitCode(), execution.getErrorMessage()
        );
    }
}

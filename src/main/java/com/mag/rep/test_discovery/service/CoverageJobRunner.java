package com.mag.rep.test_discovery.service;

import com.mag.rep.change_analysis.entity.CodeChange;
import com.mag.rep.change_analysis.repository.CodeChangeRepository;
import com.mag.rep.test_discovery.entity.CoverageJob;
import com.mag.rep.test_discovery.entity.TestCase;
import com.mag.rep.test_discovery.entity.TestCoverage;
import com.mag.rep.test_discovery.repository.CoverageJobRepository;
import com.mag.rep.test_discovery.repository.TestCaseRepository;
import com.mag.rep.test_discovery.repository.TestCoverageRepository;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.Duration;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Stream;

@Service
public class CoverageJobRunner {
    private static final String JACOCO_PLUGIN = "org.jacoco:jacoco-maven-plugin:0.8.13";
    private static final int TEST_TIMEOUT_SECONDS = 180;
    private static final Pattern SAFE_TEST_NAME = Pattern.compile("[A-Za-z0-9_.$#]+");

    private final CoverageJobRepository coverageJobRepository;
    private final TestCaseRepository testCaseRepository;
    private final TestCoverageRepository testCoverageRepository;
    private final CodeChangeRepository codeChangeRepository;
    private final JaCoCoXmlParser jaCoCoXmlParser;

    public CoverageJobRunner(CoverageJobRepository coverageJobRepository,
                             TestCaseRepository testCaseRepository,
                             TestCoverageRepository testCoverageRepository,
                             CodeChangeRepository codeChangeRepository,
                             JaCoCoXmlParser jaCoCoXmlParser) {
        this.coverageJobRepository = coverageJobRepository;
        this.testCaseRepository = testCaseRepository;
        this.testCoverageRepository = testCoverageRepository;
        this.codeChangeRepository = codeChangeRepository;
        this.jaCoCoXmlParser = jaCoCoXmlParser;
    }

    @Async("testExecutionExecutor")
    public void run(UUID jobId) {
        CoverageJob job = coverageJobRepository.findById(jobId)
            .orElseThrow(() -> new IllegalStateException("Coverage job was not found: " + jobId));
        job.start();
        coverageJobRepository.save(job);

        List<TestCase> testCases = testCaseRepository.findByAnalysisId(job.getAnalysis().getId());
        Path workspace = Path.of(System.getProperty("java.io.tmpdir"), "test-prioritization",
            job.getAnalysis().getProject().getId().toString());
        Map<String, Set<Integer>> changedClasses = changedProductionClasses(job.getAnalysis().getId());
        List<String> failures = new ArrayList<>();
        int measuredTests = 0;
        Path temporaryRoot = null;

        try {
            if (!Files.isRegularFile(workspace.resolve("pom.xml"))) {
                throw new IllegalStateException(
                    "Per-test JaCoCo coverage currently requires a Maven pom.xml at repository root"
                );
            }
            if (changedClasses.isEmpty()) {
                throw new IllegalStateException(
                    "No changed Java production classes were found; test-to-change coverage cannot be measured"
                );
            }
            temporaryRoot = Files.createTempDirectory("test-prioritization-coverage-");
            int completed = 0;
            for (TestCase testCase : testCases) {
                try {
                    Map<String, JaCoCoXmlParser.LineCoverage> classCoverage =
                        measureTest(workspace, temporaryRoot, testCase);
                    if (saveChangedCodeCoverage(testCase, classCoverage, changedClasses)) {
                        measuredTests++;
                    }
                } catch (Exception exception) {
                    failures.add(testCase.getClassName() + "#" + testCase.getMethodName()
                        + ": " + exception.getMessage());
                }
                completed++;
                updateProgress(jobId, completed);
            }

            CoverageJob completedJob = coverageJobRepository.findById(jobId).orElseThrow();
            if (measuredTests == 0) {
                String reason = failures.isEmpty()
                    ? "JaCoCo did not report coverage for any changed production class"
                    : String.join("; ", failures.stream().limit(5).toList());
                completedJob.fail(reason);
            } else if (!failures.isEmpty()) {
                completedJob.completeWithWarnings(
                    String.join("; ", failures.stream().limit(5).toList())
                );
            } else {
                completedJob.complete();
            }
            coverageJobRepository.save(completedJob);
        } catch (Exception exception) {
            CoverageJob failedJob = coverageJobRepository.findById(jobId).orElseThrow();
            failedJob.fail(exception.getMessage());
            coverageJobRepository.save(failedJob);
        } finally {
            if (temporaryRoot != null) {
                deleteTree(temporaryRoot);
            }
        }
    }

    private Map<String, JaCoCoXmlParser.LineCoverage> measureTest(
        Path workspace, Path temporaryRoot, TestCase testCase) throws Exception {
        if (!SAFE_TEST_NAME.matcher(testCase.getClassName()).matches()
            || !SAFE_TEST_NAME.matcher(testCase.getMethodName()).matches()) {
            throw new IllegalArgumentException("Test class or method name contains unsupported characters");
        }

        String selector = testCase.getClassName() + "#" + testCase.getMethodName();
        Path testOutput = Files.createDirectory(temporaryRoot.resolve(UUID.randomUUID().toString()));
        Path executionData = testOutput.resolve("coverage.exec");
        Path processLog = testOutput.resolve("maven.log");

        List<String> command = mavenCommand(workspace);
        command.add("-B");
        command.add("-Dmaven.test.failure.ignore=true");
        command.add("-Dtest=" + selector);
        command.add("-Djacoco.destFile=" + executionData.toAbsolutePath());
        command.add("-Djacoco.dataFile=" + executionData.toAbsolutePath());
        command.add(JACOCO_PLUGIN + ":prepare-agent");
        command.add("test");
        command.add(JACOCO_PLUGIN + ":report");
        Path xmlReport = workspace.resolve("target/site/jacoco/jacoco.xml");
        Files.deleteIfExists(xmlReport);

        ProcessBuilder builder = new ProcessBuilder(command)
            .directory(workspace.toFile())
            .redirectErrorStream(true)
            .redirectOutput(processLog.toFile());
        Process process = builder.start();
        boolean finished = process.waitFor(TEST_TIMEOUT_SECONDS, java.util.concurrent.TimeUnit.SECONDS);
        if (!finished) {
            process.descendants().forEach(ProcessHandle::destroyForcibly);
            process.destroyForcibly();
            process.waitFor();
            throw new IllegalStateException("Test timed out after " + TEST_TIMEOUT_SECONDS + " seconds");
        }
        if (process.exitValue() != 0) {
            throw new IllegalStateException("Maven/JaCoCo failed: " + readLogTail(processLog));
        }

        if (!Files.isRegularFile(xmlReport)) {
            throw new IllegalStateException("JaCoCo XML report was not generated");
        }
        return jaCoCoXmlParser.parse(xmlReport);
    }

    private List<String> mavenCommand(Path workspace) {
        boolean windows = System.getProperty("os.name").toLowerCase(Locale.ROOT).contains("win");
        Path windowsWrapper = workspace.resolve("mvnw.cmd");
        Path unixWrapper = workspace.resolve("mvnw");
        if (windows && Files.isRegularFile(windowsWrapper)) {
            return new ArrayList<>(List.of("cmd.exe", "/c", windowsWrapper.toString()));
        }
        if (!windows && Files.isRegularFile(unixWrapper)) {
            return new ArrayList<>(List.of(unixWrapper.toAbsolutePath().toString()));
        }
        return new ArrayList<>(List.of("mvn"));
    }

    private Map<String, Set<Integer>> changedProductionClasses(UUID analysisId) {
        Map<String, Set<Integer>> result = new HashMap<>();
        for (CodeChange change : codeChangeRepository.findByAnalysisId(analysisId)) {
            if (change.getFilePath().contains("/src/test/") || change.getFilePath().startsWith("src/test/")) {
                continue;
            }
            String changedClasses = change.getChangedClasses();
            if (changedClasses != null && !changedClasses.isBlank()) {
                Set<Integer> lineNumbers = parseLineNumbers(change.getChangedLines());
                Arrays.stream(changedClasses.split(","))
                    .map(String::trim)
                    .filter(name -> !name.isEmpty())
                    .forEach(name -> result.computeIfAbsent(name, ignored -> new HashSet<>())
                        .addAll(lineNumbers));
            }
        }
        return result;
    }

    private Set<Integer> parseLineNumbers(String changedLines) {
        if (changedLines == null || changedLines.isBlank()) {
            return Set.of();
        }
        Set<Integer> result = new HashSet<>();
        for (String line : changedLines.split(",")) {
            result.add(Integer.parseInt(line));
        }
        return result;
    }

    private boolean saveChangedCodeCoverage(
        TestCase testCase,
        Map<String, JaCoCoXmlParser.LineCoverage> classCoverage,
        Map<String, Set<Integer>> changedClasses) {
        testCoverageRepository.deleteByTestCaseId(testCase.getId());
        int coveredLines = 0;
        int totalLines = 0;
        boolean matched = false;

        for (Map.Entry<String, JaCoCoXmlParser.LineCoverage> entry : classCoverage.entrySet()) {
            String reportName = entry.getKey();
            String simpleName = reportName.substring(reportName.lastIndexOf('.') + 1);
            Set<Integer> changedLineNumbers = changedClasses.entrySet().stream()
                .filter(changedClass -> changedClass.getKey().equals(simpleName)
                    || reportName.equals(changedClass.getKey())
                    || reportName.endsWith("." + changedClass.getKey()))
                .flatMap(changedClass -> changedClass.getValue().stream())
                .collect(java.util.stream.Collectors.toSet());
            if (changedLineNumbers.isEmpty()) {
                continue;
            }

            int classCovered = 0;
            int classMissed = 0;
            for (Integer changedLine : changedLineNumbers) {
                JaCoCoXmlParser.LineStatus line = entry.getValue().lines().get(changedLine);
                if (line == null || !line.isExecutable()) {
                    continue;
                }
                if (line.isCovered()) {
                    classCovered++;
                } else {
                    classMissed++;
                }
            }
            if (classCovered + classMissed == 0) {
                continue;
            }
            testCoverageRepository.save(new TestCoverage(
                testCase, reportName, classCovered, classMissed
            ));
            coveredLines += classCovered;
            totalLines += classCovered + classMissed;
            matched = true;
        }

        if (matched && totalLines > 0) {
            testCase.setCoverageRatio((double) coveredLines / totalLines);
            testCaseRepository.save(testCase);
            return true;
        }
        testCase.setCoverageRatio(null);
        testCaseRepository.save(testCase);
        return false;
    }

    private void updateProgress(UUID jobId, int completed) {
        CoverageJob job = coverageJobRepository.findById(jobId).orElseThrow();
        job.progress(completed);
        coverageJobRepository.save(job);
    }

    private String readLogTail(Path processLog) throws IOException {
        if (!Files.isRegularFile(processLog)) {
            return "No build log was produced";
        }
        byte[] content = Files.readAllBytes(processLog);
        int start = Math.max(0, content.length - 6000);
        return new String(content, start, content.length - start, StandardCharsets.UTF_8);
    }

    private void deleteTree(Path root) {
        try (Stream<Path> paths = Files.walk(root)) {
            paths.sorted(Comparator.reverseOrder()).forEach(path -> {
                try {
                    Files.deleteIfExists(path);
                } catch (IOException exception) {
                    throw new IllegalStateException("Unable to clean temporary coverage output " + path, exception);
                }
            });
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to clean temporary coverage output " + root, exception);
        }
    }
}

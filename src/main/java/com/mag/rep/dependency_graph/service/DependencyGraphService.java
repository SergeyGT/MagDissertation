package com.mag.rep.dependency_graph.service;

import com.github.javaparser.StaticJavaParser;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.expr.MethodCallExpr;
import com.mag.rep.change_analysis.entity.CodeChange;
import com.mag.rep.change_analysis.repository.CodeChangeRepository;
import com.mag.rep.common.exception.ResourceNotFoundException;
import com.mag.rep.dependency_graph.dto.GraphResponse;
import com.mag.rep.dependency_graph.entity.GraphEdge;
import com.mag.rep.dependency_graph.entity.GraphNode;
import com.mag.rep.dependency_graph.repository.GraphEdgeRepository;
import com.mag.rep.dependency_graph.repository.GraphNodeRepository;
import com.mag.rep.repository_analysis.entity.Analysis;
import com.mag.rep.repository_analysis.repository.AnalysisRepository;
import com.mag.rep.test_discovery.entity.TestCase;
import com.mag.rep.test_discovery.repository.TestCaseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Stream;

@Service
public class DependencyGraphService {
    private final AnalysisRepository analysisRepository;
    private final CodeChangeRepository codeChangeRepository;
    private final GraphNodeRepository graphNodeRepository;
    private final GraphEdgeRepository graphEdgeRepository;
    private final TestCaseRepository testCaseRepository;

    public DependencyGraphService(AnalysisRepository analysisRepository,
                                  CodeChangeRepository codeChangeRepository,
                                  GraphNodeRepository graphNodeRepository,
                                  GraphEdgeRepository graphEdgeRepository,
                                  TestCaseRepository testCaseRepository) {
        this.analysisRepository = analysisRepository;
        this.codeChangeRepository = codeChangeRepository;
        this.graphNodeRepository = graphNodeRepository;
        this.graphEdgeRepository = graphEdgeRepository;
        this.testCaseRepository = testCaseRepository;
    }

    @Transactional
    public GraphResponse build(UUID analysisId) {
        Analysis analysis = analysisRepository.findById(analysisId)
            .orElseThrow(() -> new ResourceNotFoundException("Analysis " + analysisId + " was not found"));
        graphEdgeRepository.deleteAll(graphEdgeRepository.findByAnalysisId(analysisId));
        graphNodeRepository.deleteAll(graphNodeRepository.findByAnalysisId(analysisId));

        Set<String> changedClasses = new HashSet<>();
        for (CodeChange change : codeChangeRepository.findByAnalysisId(analysisId)) {
            if (change.getChangedClasses() != null) {
                Arrays.stream(change.getChangedClasses().split(","))
                    .map(String::trim)
                    .filter(value -> !value.isEmpty())
                    .forEach(changedClasses::add);
            }
        }

        Path workspace = Path.of(System.getProperty("java.io.tmpdir"), "test-prioritization",
            analysis.getProject().getId().toString());
        Map<String, GraphNode> nodesByName = new HashMap<>();
        try (Stream<Path> files = Files.walk(workspace)) {
            files.filter(path -> path.toString().endsWith(".java"))
                .filter(path -> !path.toString().contains("src/test"))
                .forEach(path -> parseSource(path, workspace, analysis, changedClasses, nodesByName));
        } catch (Exception exception) {
            throw new IllegalStateException("Unable to build dependency graph: " + exception.getMessage(), exception);
        }

        for (TestCase testCase : testCaseRepository.findByAnalysisId(analysisId)) {
            GraphNode testNode = graphNodeRepository.save(new GraphNode(
                analysis, "TEST", testCase.getClassName() + "#" + testCase.getMethodName(),
                testCase.getSourcePath(), false
            ));
            nodesByName.put(testNode.getQualifiedName(), testNode);
            for (GraphNode changed : nodesByName.values()) {
                if (changed.isChanged() && "CLASS".equals(changed.getNodeType())
                    && testCase.getCoverageRatio() != null && testCase.getCoverageRatio() > 0.0) {
                    graphEdgeRepository.save(new GraphEdge(analysis, testNode, changed, "COVERS"));
                }
            }
        }
        return find(analysisId);
    }

    private void parseSource(Path path, Path workspace, Analysis analysis,
                             Set<String> changedClasses, Map<String, GraphNode> nodesByName) {
        try {
            CompilationUnit unit = StaticJavaParser.parse(path);
            String packageName = unit.getPackageDeclaration()
                .map(p -> p.getNameAsString() + ".").orElse("");
            for (ClassOrInterfaceDeclaration type : unit.findAll(ClassOrInterfaceDeclaration.class)) {
                String className = packageName + type.getNameAsString();
                GraphNode classNode = graphNodeRepository.save(new GraphNode(
                    analysis, "CLASS", className,
                    workspace.relativize(path).toString().replace('\\', '/'),
                    changedClasses.contains(type.getNameAsString())
                ));
                nodesByName.put(className, classNode);
                for (MethodDeclaration method : type.getMethods()) {
                    String methodName = className + "#" + method.getNameAsString();
                    GraphNode methodNode = graphNodeRepository.save(new GraphNode(
                        analysis, "METHOD", methodName,
                        workspace.relativize(path).toString().replace('\\', '/'),
                        changedClasses.contains(type.getNameAsString())
                    ));
                    nodesByName.put(methodName, methodNode);
                    graphEdgeRepository.save(new GraphEdge(analysis, classNode, methodNode, "DEPENDS_ON"));
                    for (MethodCallExpr call : method.findAll(MethodCallExpr.class)) {
                        String calledName = call.getNameAsString();
                        nodesByName.entrySet().stream()
                            .filter(entry -> entry.getKey().endsWith("#" + calledName))
                            .forEach(entry -> graphEdgeRepository.save(
                                new GraphEdge(analysis, methodNode, entry.getValue(), "CALLS")
                            ));
                    }
                }
            }
        } catch (Exception exception) {
            throw new IllegalStateException("Unable to parse source " + path + ": " + exception.getMessage(), exception);
        }
    }

    @Transactional(readOnly = true)
    public GraphResponse find(UUID analysisId) {
        List<GraphNode> nodes = graphNodeRepository.findByAnalysisId(analysisId);
        List<GraphEdge> edges = graphEdgeRepository.findByAnalysisId(analysisId);
        return new GraphResponse(
            nodes.stream().map(node -> new GraphResponse.GraphNodeDto(
                node.getId(), node.getNodeType(), node.getQualifiedName(),
                node.getSourcePath(), node.isChanged()
            )).toList(),
            edges.stream().map(edge -> new GraphResponse.GraphEdgeDto(
                edge.getSource().getId(), edge.getTarget().getId(), edge.getEdgeType()
            )).toList()
        );
    }
}

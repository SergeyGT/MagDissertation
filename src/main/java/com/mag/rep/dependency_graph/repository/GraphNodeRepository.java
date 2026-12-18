package com.mag.rep.dependency_graph.repository;

import com.mag.rep.dependency_graph.entity.GraphNode;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface GraphNodeRepository extends JpaRepository<GraphNode, UUID> {
    List<GraphNode> findByAnalysisId(UUID analysisId);
    Optional<GraphNode> findByAnalysisIdAndQualifiedName(UUID analysisId, String qualifiedName);
}

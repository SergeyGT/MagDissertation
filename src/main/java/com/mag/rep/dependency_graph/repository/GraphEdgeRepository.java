package com.mag.rep.dependency_graph.repository;

import com.mag.rep.dependency_graph.entity.GraphEdge;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface GraphEdgeRepository extends JpaRepository<GraphEdge, UUID> {
    List<GraphEdge> findByAnalysisId(UUID analysisId);
}

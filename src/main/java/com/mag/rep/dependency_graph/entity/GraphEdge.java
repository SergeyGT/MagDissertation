package com.mag.rep.dependency_graph.entity;

import com.mag.rep.repository_analysis.entity.Analysis;
import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "graph_edges")
public class GraphEdge {
    @Id
    private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "analysis_id")
    private Analysis analysis;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "source_id")
    private GraphNode source;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "target_id")
    private GraphNode target;
    @Column(name = "edge_type", nullable = false)
    private String edgeType;

    protected GraphEdge() {
    }

    public GraphEdge(Analysis analysis, GraphNode source, GraphNode target, String edgeType) {
        this.id = UUID.randomUUID();
        this.analysis = analysis;
        this.source = source;
        this.target = target;
        this.edgeType = edgeType;
    }

    public UUID getId() { return id; }
    public GraphNode getSource() { return source; }
    public GraphNode getTarget() { return target; }
    public String getEdgeType() { return edgeType; }
}

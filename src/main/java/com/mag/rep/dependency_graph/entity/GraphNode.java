package com.mag.rep.dependency_graph.entity;

import com.mag.rep.repository_analysis.entity.Analysis;
import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "graph_nodes")
public class GraphNode {
    @Id
    private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "analysis_id")
    private Analysis analysis;
    @Column(name = "node_type", nullable = false)
    private String nodeType;
    @Column(name = "qualified_name", nullable = false)
    private String qualifiedName;
    @Column(name = "source_path")
    private String sourcePath;
    @Column(nullable = false)
    private boolean changed;

    protected GraphNode() {
    }

    public GraphNode(Analysis analysis, String nodeType, String qualifiedName,
                     String sourcePath, boolean changed) {
        this.id = UUID.randomUUID();
        this.analysis = analysis;
        this.nodeType = nodeType;
        this.qualifiedName = qualifiedName;
        this.sourcePath = sourcePath;
        this.changed = changed;
    }

    public UUID getId() { return id; }
    public String getNodeType() { return nodeType; }
    public String getQualifiedName() { return qualifiedName; }
    public String getSourcePath() { return sourcePath; }
    public boolean isChanged() { return changed; }
}

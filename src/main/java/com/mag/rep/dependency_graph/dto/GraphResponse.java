package com.mag.rep.dependency_graph.dto;

import java.util.List;
import java.util.UUID;

public record GraphResponse(List<GraphNodeDto> nodes, List<GraphEdgeDto> edges) {
    public record GraphNodeDto(UUID id, String type, String name, String sourcePath, boolean changed) {}
    public record GraphEdgeDto(UUID source, UUID target, String type) {}
}

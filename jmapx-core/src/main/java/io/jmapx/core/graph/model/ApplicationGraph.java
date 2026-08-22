package io.jmapx.core.graph.model;

import java.util.List;
import java.util.Map;
import java.util.Objects;

public record ApplicationGraph(
        String schemaVersion,
        Map<String, Object> metadata,
        List<GraphNode> nodes,
        List<GraphEdge> edges
) {
    public ApplicationGraph {
        schemaVersion = schemaVersion == null ? "1" : schemaVersion;
        metadata = metadata == null ? Map.of() : Map.copyOf(metadata);
        nodes = nodes == null ? List.of() : List.copyOf(nodes);
        edges = edges == null ? List.of() : List.copyOf(edges);
    }
}

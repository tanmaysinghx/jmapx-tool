package io.jmapx.core.graph.model;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public record GraphNode(
        String id,
        NodeType type,
        String label,
        String packagePath,
        Optional<String> parentId,
        Map<String, Object> attributes
) {
    public GraphNode {
        Objects.requireNonNull(id, "id must not be null");
        Objects.requireNonNull(type, "type must not be null");
        Objects.requireNonNull(label, "label must not be null");
        packagePath = packagePath == null ? "" : packagePath;
        parentId = parentId == null ? Optional.empty() : parentId;
        attributes = attributes == null ? Map.of() : Map.copyOf(attributes);
    }
}

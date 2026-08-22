package io.jmapx.core.graph.model;

import io.jmapx.api.graph.ResolutionConfidence;

import java.util.Map;
import java.util.Objects;

public record GraphEdge(
        String id,
        String sourceId,
        String targetId,
        EdgeType type,
        ResolutionConfidence confidence,
        Evidence evidence,
        Map<String, Object> attributes
) {
    public GraphEdge {
        Objects.requireNonNull(id, "id must not be null");
        Objects.requireNonNull(sourceId, "sourceId must not be null");
        Objects.requireNonNull(targetId, "targetId must not be null");
        Objects.requireNonNull(type, "type must not be null");
        confidence = confidence == null ? ResolutionConfidence.EXACT : confidence;
        evidence = evidence == null ? Evidence.empty() : evidence;
        attributes = attributes == null ? Map.of() : Map.copyOf(attributes);
    }
}

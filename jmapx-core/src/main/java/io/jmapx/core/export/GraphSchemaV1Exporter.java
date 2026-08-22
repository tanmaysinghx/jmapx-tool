package io.jmapx.core.export;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import io.jmapx.core.graph.model.ApplicationGraph;
import io.jmapx.core.graph.model.Evidence;
import io.jmapx.core.graph.model.GraphEdge;
import io.jmapx.core.graph.model.GraphNode;

import java.io.IOException;
import java.io.OutputStream;
import java.io.StringWriter;
import java.util.HashMap;
import java.util.Map;

public class GraphSchemaV1Exporter {

    private final ObjectMapper objectMapper;

    public GraphSchemaV1Exporter() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
    }

    public String exportToJson(ApplicationGraph graph) throws IOException {
        Map<String, Object> root = buildVersionedRoot(graph);
        StringWriter writer = new StringWriter();
        objectMapper.writeValue(writer, root);
        return writer.toString();
    }

    public void exportToJson(ApplicationGraph graph, OutputStream outputStream) throws IOException {
        Map<String, Object> root = buildVersionedRoot(graph);
        objectMapper.writeValue(outputStream, root);
    }

    private Map<String, Object> buildVersionedRoot(ApplicationGraph graph) {
        Map<String, Object> root = new HashMap<>();
        root.put("schemaVersion", graph.schemaVersion());
        root.put("metadata", graph.metadata());
        root.put("nodes", graph.nodes().stream().map(this::transformNode).toList());
        root.put("edges", graph.edges().stream().map(this::transformEdge).toList());
        return root;
    }

    private Map<String, Object> transformNode(GraphNode node) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", node.id());
        map.put("type", node.type().name());
        map.put("label", node.label());
        map.put("package", node.packagePath());
        map.put("parent", node.parentId().orElse(null));
        map.put("attributes", node.attributes());
        return map;
    }

    private Map<String, Object> transformEdge(GraphEdge edge) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", edge.id());
        map.put("source", edge.sourceId());
        map.put("target", edge.targetId());
        map.put("type", edge.type().name());
        map.put("confidence", edge.confidence().name());
        map.put("evidence", transformEvidence(edge.evidence()));
        map.put("attributes", edge.attributes());
        return map;
    }

    private Map<String, Object> transformEvidence(Evidence ev) {
        Map<String, Object> map = new HashMap<>();
        ev.opcode().ifPresent(o -> map.put("opcode", o));
        ev.descriptor().ifPresent(d -> map.put("descriptor", d));
        ev.instruction().ifPresent(i -> map.put("instruction", i));
        ev.sourceFile().ifPresent(s -> map.put("sourceFile", s));
        ev.lineNumber().ifPresent(l -> map.put("lineNumber", l));
        ev.annotation().ifPresent(a -> map.put("annotation", a));
        return map;
    }
}

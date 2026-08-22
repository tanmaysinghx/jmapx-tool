package io.jmapx.core.export;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import io.jmapx.api.diagnostic.AnalysisDiagnostic;
import io.jmapx.api.graph.CallEdge;
import io.jmapx.api.model.ApplicationModel;
import io.jmapx.api.model.ClassInfo;
import io.jmapx.api.model.DependencyInfo;
import io.jmapx.api.model.FieldInfo;
import io.jmapx.api.model.MethodInfo;

import java.io.IOException;
import java.io.OutputStream;
import java.io.StringWriter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class JsonModelExporter {

    private final ObjectMapper objectMapper;

    public JsonModelExporter() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
    }

    public String exportToJson(ApplicationModel model) throws IOException {
        Map<String, Object> root = buildVersionedMap(model);
        StringWriter writer = new StringWriter();
        objectMapper.writeValue(writer, root);
        return writer.toString();
    }

    public void exportToJson(ApplicationModel model, OutputStream outputStream) throws IOException {
        Map<String, Object> root = buildVersionedMap(model);
        objectMapper.writeValue(outputStream, root);
    }

    private Map<String, Object> buildVersionedMap(ApplicationModel model) {
        Map<String, Object> root = new HashMap<>();
        root.put("schemaVersion", "1");
        root.put("application", Map.of(
                "name", model.name(),
                "type", model.applicationType().name()
        ));
        root.put("classes", model.classes().stream().map(this::transformClassInfo).toList());
        root.put("packages", model.packages());
        root.put("dependencies", model.dependencies());
        root.put("relationships", model.callGraph().edges());
        root.put("diagnostics", model.diagnostics().stream().map(this::transformDiagnostic).toList());
        return root;
    }

    private Map<String, Object> transformClassInfo(ClassInfo c) {
        Map<String, Object> map = new HashMap<>();
        map.put("className", c.className());
        map.put("packageName", c.packageName());
        map.put("accessFlags", c.accessFlags());
        map.put("superClass", c.superClass().orElse(null));
        map.put("interfaces", c.interfaces());
        map.put("methods", c.methods().stream().map(this::transformMethodInfo).toList());
        map.put("fields", c.fields());
        map.put("annotations", c.annotations());
        map.put("sourceFile", c.sourceFile().orElse(null));
        map.put("isInterface", c.isInterface());
        map.put("isRecord", c.isRecord());
        map.put("isEnum", c.isEnum());
        return map;
    }

    private Map<String, Object> transformMethodInfo(MethodInfo m) {
        Map<String, Object> map = new HashMap<>();
        map.put("className", m.className());
        map.put("name", m.name());
        map.put("descriptor", m.descriptor());
        map.put("returnType", m.returnType());
        map.put("parameterTypes", m.parameterTypes());
        map.put("accessFlags", m.accessFlags());
        map.put("annotations", m.annotations());
        map.put("calledMethods", m.calledMethods());
        return map;
    }

    private Map<String, Object> transformDiagnostic(AnalysisDiagnostic d) {
        Map<String, Object> map = new HashMap<>();
        map.put("level", d.level().name());
        map.put("code", d.code().name());
        map.put("message", d.message());
        map.put("targetContext", d.targetContext());
        map.put("cause", d.cause().orElse(null));
        return map;
    }
}

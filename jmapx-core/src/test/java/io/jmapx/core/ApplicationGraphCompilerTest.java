package io.jmapx.core;

import io.jmapx.api.JMapX;
import io.jmapx.api.model.ApplicationModel;
import io.jmapx.core.export.GraphSchemaV1Exporter;
import io.jmapx.core.graph.ApplicationGraphCompiler;
import io.jmapx.core.graph.model.ApplicationGraph;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

class ApplicationGraphCompilerTest {

    @Test
    @DisplayName("Compiles ApplicationModel into canonical ApplicationGraph and exports JSON Schema v1")
    void testCompileApplicationGraph() throws Exception {
        String testClassResource = ApplicationGraphCompilerTest.class.getName().replace('.', '/') + ".class";
        String classPathUrl = ApplicationGraphCompilerTest.class.getClassLoader().getResource(testClassResource).getPath();
        Path classFilePath = Path.of(classPathUrl);

        ApplicationModel model = JMapX.analyze(classFilePath);
        ApplicationGraphCompiler compiler = new ApplicationGraphCompiler();
        ApplicationGraph graph = compiler.compile(model);

        assertThat(graph).isNotNull();
        assertThat(graph.schemaVersion()).isEqualTo("1");
        assertThat(graph.nodes()).isNotEmpty();

        GraphSchemaV1Exporter exporter = new GraphSchemaV1Exporter();
        String json = exporter.exportToJson(graph);

        assertThat(json).contains("\"schemaVersion\" : \"1\"");
        assertThat(json).contains("\"nodes\" :");
        assertThat(json).contains("\"edges\" :");
        assertThat(json).contains("ApplicationGraphCompilerTest");
    }
}

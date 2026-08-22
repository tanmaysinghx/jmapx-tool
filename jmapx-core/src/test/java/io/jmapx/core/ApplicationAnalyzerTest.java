package io.jmapx.core;

import io.jmapx.api.JMapX;
import io.jmapx.api.model.ApplicationModel;
import io.jmapx.api.model.ClassInfo;
import io.jmapx.core.export.JsonModelExporter;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class ApplicationAnalyzerTest {

    @Test
    @DisplayName("Analyzes runtime test class using SPI provider end-to-end")
    void testAnalyzeCurrentClass() throws Exception {
        String testClassResource = ApplicationAnalyzerTest.class.getName().replace('.', '/') + ".class";
        String classPathUrl = ApplicationAnalyzerTest.class.getClassLoader().getResource(testClassResource).getPath();
        Path classFilePath = Path.of(classPathUrl);

        ApplicationModel model = JMapX.analyze(classFilePath);

        assertThat(model).isNotNull();
        assertThat(model.classes()).isNotEmpty();

        Optional<ClassInfo> classInfo = model.findClass(ApplicationAnalyzerTest.class.getName());
        assertThat(classInfo).isPresent();
        assertThat(classInfo.get().packageName()).isEqualTo("io.jmapx.core");

        // Verify JSON Exporter
        JsonModelExporter exporter = new JsonModelExporter();
        String json = exporter.exportToJson(model);
        assertThat(json).contains("\"schemaVersion\" : \"1\"");
        assertThat(json).contains("ApplicationAnalyzerTest");
    }
}

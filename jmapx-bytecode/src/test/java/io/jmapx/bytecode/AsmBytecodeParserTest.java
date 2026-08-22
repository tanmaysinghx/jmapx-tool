package io.jmapx.bytecode;

import io.jmapx.bytecode.asm.AsmBytecodeParser;
import io.jmapx.bytecode.model.ParsedClass;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class AsmBytecodeParserTest {

    @Test
    @DisplayName("Parses self compiled class file bytecode using ASM")
    void testParseSelfClass() throws Exception {
        AsmBytecodeParser parser = new AsmBytecodeParser();
        String resourcePath = AsmBytecodeParserTest.class.getName().replace('.', '/') + ".class";

        try (InputStream stream = AsmBytecodeParserTest.class.getClassLoader().getResourceAsStream(resourcePath)) {
            assertThat(stream).isNotNull();
            Optional<ParsedClass> result = parser.parseClass(stream, "test.jar");

            assertThat(result).isPresent();
            ParsedClass parsedClass = result.get();

            assertThat(parsedClass.className()).isEqualTo(AsmBytecodeParserTest.class.getName());
            assertThat(parsedClass.packageName()).isEqualTo("io.jmapx.bytecode");
            assertThat(parsedClass.methods()).isNotEmpty();
        }
    }
}

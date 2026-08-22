package io.jmapx.bytecode.asm;

import io.jmapx.bytecode.model.ParsedClass;
import io.jmapx.bytecode.reader.BytecodeParser;
import org.objectweb.asm.ClassReader;

import java.io.InputStream;
import java.util.Optional;

public class AsmBytecodeParser implements BytecodeParser {

    @Override
    public Optional<ParsedClass> parseClass(InputStream inputStream, String originArchive) {
        try {
            ClassReader reader = new ClassReader(inputStream);
            AsmClassVisitor visitor = new AsmClassVisitor(originArchive);
            reader.accept(visitor, ClassReader.SKIP_FRAMES);
            return Optional.of(visitor.toParsedClass());
        } catch (Exception e) {
            System.err.println("[JMapX Bytecode Warning] Failed to parse class entry in " + originArchive + ": " + e.getMessage());
            return Optional.empty();
        }
    }
}

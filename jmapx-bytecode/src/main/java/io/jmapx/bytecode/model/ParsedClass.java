package io.jmapx.bytecode.model;

import java.util.List;
import java.util.Optional;

public record ParsedClass(
        String className,
        String internalName,
        String packageName,
        int accessFlags,
        int classVersion,
        Optional<String> superClass,
        List<String> interfaces,
        List<ParsedMethod> methods,
        List<ParsedField> fields,
        List<ParsedAnnotation> annotations,
        Optional<String> sourceFile,
        String originArchive
) {}

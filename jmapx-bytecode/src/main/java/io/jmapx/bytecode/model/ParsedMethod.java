package io.jmapx.bytecode.model;

import java.util.List;

public record ParsedMethod(
        String name,
        String descriptor,
        int accessFlags,
        List<ParsedAnnotation> annotations,
        List<ParsedCallInstruction> callInstructions
) {}

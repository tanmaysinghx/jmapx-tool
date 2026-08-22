package io.jmapx.core.graph.model;

import java.util.Optional;

public record Evidence(
        Optional<String> opcode,
        Optional<String> descriptor,
        Optional<String> instruction,
        Optional<String> sourceFile,
        Optional<Integer> lineNumber,
        Optional<String> annotation
) {
    public static Evidence empty() {
        return new Evidence(Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty());
    }

    public static Evidence forCall(String opcode, String descriptor) {
        return new Evidence(Optional.ofNullable(opcode), Optional.ofNullable(descriptor), Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty());
    }
}

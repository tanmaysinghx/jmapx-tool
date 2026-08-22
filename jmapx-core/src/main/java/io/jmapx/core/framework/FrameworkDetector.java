package io.jmapx.core.framework;

import io.jmapx.bytecode.model.ParsedClass;

import java.util.List;

public interface FrameworkDetector {

    public record FrameworkEvidence(
            String frameworkName,
            String confidence,
            List<String> evidence
    ) {}

    List<FrameworkEvidence> detectFrameworks(List<ParsedClass> parsedClasses);
}

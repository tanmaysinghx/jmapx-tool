package io.jmapx.bytecode.model;

import java.util.Map;

public record ParsedAnnotation(
        String descriptor,
        String className,
        Map<String, Object> values
) {}

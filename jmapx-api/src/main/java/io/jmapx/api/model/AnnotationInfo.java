package io.jmapx.api.model;

import java.util.Collections;
import java.util.Map;
import java.util.Objects;

/**
 * Immutable metadata representation of a Java annotation attached to a class, method, or field.
 *
 * @param name fully qualified annotation class name
 * @param values key-value pairs of annotation attributes
 */
public record AnnotationInfo(
        String name,
        Map<String, Object> values
) {
    public AnnotationInfo {
        Objects.requireNonNull(name, "annotation name must not be null");
        values = values == null ? Map.of() : Collections.unmodifiableMap(values);
    }
}

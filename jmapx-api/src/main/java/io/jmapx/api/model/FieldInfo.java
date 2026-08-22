package io.jmapx.api.model;

import java.util.List;
import java.util.Objects;

/**
 * Immutable metadata representation of a field declared within a Java class.
 *
 * @param name field identifier name
 * @param descriptor JVM field type descriptor (e.g. Ljava/lang/String;)
 * @param type human-readable Java type name
 * @param accessFlags JVM access modifier bitmask
 * @param annotations annotations present on this field
 */
public record FieldInfo(
        String name,
        String descriptor,
        String type,
        int accessFlags,
        List<AnnotationInfo> annotations
) {
    public FieldInfo {
        Objects.requireNonNull(name, "field name must not be null");
        Objects.requireNonNull(descriptor, "descriptor must not be null");
        Objects.requireNonNull(type, "type must not be null");
        annotations = annotations == null ? List.of() : List.copyOf(annotations);
    }
}

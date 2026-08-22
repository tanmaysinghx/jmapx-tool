package io.jmapx.api.model;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Immutable domain representation of a analyzed Java class, interface, enum, or record.
 *
 * @param className fully qualified class name in dot notation (e.g. com.example.Service)
 * @param packageName enclosing package name
 * @param accessFlags JVM access flags bitmask
 * @param superClass fully qualified superclass name, if present
 * @param interfaces implemented interface names
 * @param methods declared methods and constructors
 * @param fields declared fields
 * @param annotations annotations present on the class declaration
 * @param sourceFile source filename metadata if present in class file debug attribute
 * @param isInterface true if this represents a Java interface
 * @param isRecord true if this represents a Java record
 * @param isEnum true if this represents a Java enum
 */
public record ClassInfo(
        String className,
        String packageName,
        int accessFlags,
        Optional<String> superClass,
        List<String> interfaces,
        List<MethodInfo> methods,
        List<FieldInfo> fields,
        List<AnnotationInfo> annotations,
        Optional<String> sourceFile,
        boolean isInterface,
        boolean isRecord,
        boolean isEnum
) {
    public ClassInfo {
        Objects.requireNonNull(className, "className must not be null");
        Objects.requireNonNull(packageName, "packageName must not be null");
        superClass = superClass == null ? Optional.empty() : superClass;
        interfaces = interfaces == null ? List.of() : List.copyOf(interfaces);
        methods = methods == null ? List.of() : List.copyOf(methods);
        fields = fields == null ? List.of() : List.copyOf(fields);
        annotations = annotations == null ? List.of() : List.copyOf(annotations);
        sourceFile = sourceFile == null ? Optional.empty() : sourceFile;
    }
}

package io.jmapx.api.model;

import io.jmapx.api.graph.MethodReference;

import java.util.List;
import java.util.Objects;

/**
 * Immutable metadata representation of a Java method or constructor.
 *
 * @param className declaring class name
 * @param name method name or &lt;init&gt; / &lt;clinit&gt;
 * @param descriptor JVM method descriptor (e.g. (Ljava/lang/String;)I)
 * @param returnType human-readable return type name
 * @param parameterTypes list of human-readable parameter type names
 * @param accessFlags JVM method access flags bitmask
 * @param annotations annotations present on the method
 * @param calledMethods static method call references discovered within the method body instructions
 */
public record MethodInfo(
        String className,
        String name,
        String descriptor,
        String returnType,
        List<String> parameterTypes,
        int accessFlags,
        List<AnnotationInfo> annotations,
        List<MethodReference> calledMethods
) {
    public MethodInfo {
        Objects.requireNonNull(className, "className must not be null");
        Objects.requireNonNull(name, "method name must not be null");
        Objects.requireNonNull(descriptor, "descriptor must not be null");
        Objects.requireNonNull(returnType, "returnType must not be null");
        parameterTypes = parameterTypes == null ? List.of() : List.copyOf(parameterTypes);
        annotations = annotations == null ? List.of() : List.copyOf(annotations);
        calledMethods = calledMethods == null ? List.of() : List.copyOf(calledMethods);
    }
}

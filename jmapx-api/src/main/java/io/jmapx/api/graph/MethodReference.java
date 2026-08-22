package io.jmapx.api.graph;

import java.util.Objects;

/**
 * Immutable reference identifier pointing to a specific Java method target.
 *
 * @param ownerClass fully qualified dot-notation owning class name
 * @param methodName method name (e.g. "getCustomer" or "&lt;init&gt;")
 * @param descriptor JVM method descriptor string (e.g. "(Ljava/lang/String;)Lcom/example/Customer;")
 */
public record MethodReference(
        String ownerClass,
        String methodName,
        String descriptor
) {
    public MethodReference {
        Objects.requireNonNull(ownerClass, "ownerClass must not be null");
        Objects.requireNonNull(methodName, "methodName must not be null");
        Objects.requireNonNull(descriptor, "descriptor must not be null");
    }

    public String toCanonicalString() {
        return ownerClass + "." + methodName + descriptor;
    }
}

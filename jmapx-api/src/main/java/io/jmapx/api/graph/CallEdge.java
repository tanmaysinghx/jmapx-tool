package io.jmapx.api.graph;

import java.util.Objects;

/**
 * Immutable call relationship edge connecting a caller method to a callee target.
 *
 * @param caller method initiating invocation
 * @param callee method receiving invocation
 * @param callType JVM invocation opcode type
 * @param confidence resolution accuracy confidence
 */
public record CallEdge(
        MethodReference caller,
        MethodReference callee,
        CallType callType,
        ResolutionConfidence confidence
) {
    public CallEdge {
        Objects.requireNonNull(caller, "caller must not be null");
        Objects.requireNonNull(callee, "callee must not be null");
        Objects.requireNonNull(callType, "callType must not be null");
        Objects.requireNonNull(confidence, "confidence must not be null");
    }
}

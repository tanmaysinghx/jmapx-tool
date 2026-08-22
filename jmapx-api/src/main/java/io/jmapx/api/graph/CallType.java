package io.jmapx.api.graph;

/**
 * JVM opcode invocation type for a method call instruction.
 */
public enum CallType {
    /** Virtual dispatch invocation (invokevirtual) */
    VIRTUAL,
    /** Interface dispatch invocation (invokeinterface) */
    INTERFACE,
    /** Static method invocation (invokestatic) */
    STATIC,
    /** Direct private/super/initializer invocation (invokespecial) */
    SPECIAL,
    /** Dynamic bootstrap method call or lambda callsite (invokedynamic) */
    DYNAMIC
}

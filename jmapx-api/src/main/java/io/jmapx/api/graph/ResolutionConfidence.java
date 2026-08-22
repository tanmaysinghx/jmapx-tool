package io.jmapx.api.graph;

/**
 * Analytical confidence rating for static call graph target resolution.
 */
public enum ResolutionConfidence {
    /**
     * Exact static target resolution. Unambiguous monomorphic call, static call, constructor call,
     * or single resolved implementation in analyzed scope.
     */
    EXACT,
    /**
     * Polymorphic or interface dispatch with multiple candidate target implementations resolved within scope.
     */
    POSSIBLE,
    /**
     * Call target points outside analyzed artifact scope (e.g. standard JDK or unparsed framework dependency).
     */
    UNKNOWN
}

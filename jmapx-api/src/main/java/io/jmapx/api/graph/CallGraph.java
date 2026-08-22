package io.jmapx.api.graph;

import java.util.List;
import java.util.Set;

/**
 * High-level queryable static call graph model.
 */
public interface CallGraph {

    /**
     * @return unmodifiable set of all call edges in the analyzed graph
     */
    Set<CallEdge> edges();

    /**
     * Finds all caller methods invoking the specified target method.
     *
     * @param target target method reference
     * @return list of incoming call edges
     */
    List<CallEdge> callersOf(MethodReference target);

    /**
     * Finds all callee methods invoked by the specified caller method.
     *
     * @param caller originating method reference
     * @return list of outgoing call edges
     */
    List<CallEdge> calleesOf(MethodReference caller);

    /**
     * Queries for a reachability path connecting source method to target method.
     *
     * @param source starting method reference
     * @param target destination method reference
     * @return ordered path of call edges, empty if unreachable
     */
    List<CallEdge> queryPath(MethodReference source, MethodReference target);
}

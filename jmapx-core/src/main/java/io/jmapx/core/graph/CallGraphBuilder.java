package io.jmapx.core.graph;

import io.jmapx.api.graph.CallEdge;
import io.jmapx.api.graph.CallGraph;
import io.jmapx.api.graph.CallType;
import io.jmapx.api.graph.MethodReference;
import io.jmapx.api.graph.ResolutionConfidence;
import io.jmapx.bytecode.model.ParsedCallInstruction;
import io.jmapx.bytecode.model.ParsedClass;
import io.jmapx.bytecode.model.ParsedMethod;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

public class CallGraphBuilder {

    public CallGraph buildCallGraph(List<ParsedClass> parsedClasses) {
        Map<String, ParsedClass> classMap = new HashMap<>();
        Map<String, Set<String>> implementationsMap = new HashMap<>();

        for (ParsedClass cls : parsedClasses) {
            classMap.put(cls.className(), cls);
            for (String intf : cls.interfaces()) {
                implementationsMap.computeIfAbsent(intf, k -> new HashSet<>()).add(cls.className());
            }
            cls.superClass().ifPresent(superCls ->
                    implementationsMap.computeIfAbsent(superCls, k -> new HashSet<>()).add(cls.className())
            );
        }

        Set<CallEdge> edges = new HashSet<>();

        for (ParsedClass callerClass : parsedClasses) {
            for (ParsedMethod callerMethod : callerClass.methods()) {
                MethodReference callerRef = new MethodReference(
                        callerClass.className(),
                        callerMethod.name(),
                        callerMethod.descriptor()
                );

                for (ParsedCallInstruction callInsn : callerMethod.callInstructions()) {
                    MethodReference targetRef = new MethodReference(
                            callInsn.targetOwner(),
                            callInsn.targetName(),
                            callInsn.targetDescriptor()
                    );

                    ResolutionConfidence confidence;
                    if (callInsn.callType() == CallType.STATIC || callInsn.callType() == CallType.SPECIAL) {
                        confidence = ResolutionConfidence.EXACT;
                    } else if (callInsn.callType() == CallType.INTERFACE || callInsn.callType() == CallType.VIRTUAL) {
                        Set<String> subTypes = implementationsMap.getOrDefault(callInsn.targetOwner(), Set.of());
                        if (subTypes.isEmpty()) {
                            confidence = ResolutionConfidence.UNKNOWN;
                        } else if (subTypes.size() == 1) {
                            confidence = ResolutionConfidence.EXACT;
                        } else {
                            confidence = ResolutionConfidence.POSSIBLE;
                        }
                    } else {
                        confidence = ResolutionConfidence.POSSIBLE;
                    }

                    edges.add(new CallEdge(callerRef, targetRef, callInsn.callType(), confidence));
                }
            }
        }

        return new SimpleCallGraph(edges);
    }

    private static class SimpleCallGraph implements CallGraph {
        private final Set<CallEdge> edges;
        private final Map<MethodReference, List<CallEdge>> callersMap;
        private final Map<MethodReference, List<CallEdge>> calleesMap;

        public SimpleCallGraph(Set<CallEdge> edges) {
            this.edges = Collections.unmodifiableSet(edges);
            this.callersMap = edges.stream().collect(Collectors.groupingBy(CallEdge::callee));
            this.calleesMap = edges.stream().collect(Collectors.groupingBy(CallEdge::caller));
        }

        @Override
        public Set<CallEdge> edges() {
            return edges;
        }

        @Override
        public List<CallEdge> callersOf(MethodReference target) {
            return callersMap.getOrDefault(target, List.of());
        }

        @Override
        public List<CallEdge> calleesOf(MethodReference caller) {
            return calleesMap.getOrDefault(caller, List.of());
        }

        @Override
        public List<CallEdge> queryPath(MethodReference source, MethodReference target) {
            List<CallEdge> path = new ArrayList<>();
            Set<MethodReference> visited = new HashSet<>();
            if (dfsPath(source, target, path, visited)) {
                return List.copyOf(path);
            }
            return List.of();
        }

        private boolean dfsPath(MethodReference current, MethodReference target, List<CallEdge> path, Set<MethodReference> visited) {
            if (Objects.equals(current, target)) {
                return true;
            }
            visited.add(current);

            for (CallEdge edge : calleesOf(current)) {
                if (!visited.contains(edge.callee())) {
                    path.add(edge);
                    if (dfsPath(edge.callee(), target, path, visited)) {
                        return true;
                    }
                    path.remove(path.size() - 1);
                }
            }
            return false;
        }
    }
}

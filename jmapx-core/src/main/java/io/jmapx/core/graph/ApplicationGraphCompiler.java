package io.jmapx.core.graph;

import io.jmapx.api.graph.CallEdge;
import io.jmapx.api.model.ApplicationModel;
import io.jmapx.api.model.ClassInfo;
import io.jmapx.api.model.DependencyInfo;
import io.jmapx.api.model.MethodInfo;
import io.jmapx.core.graph.model.ApplicationGraph;
import io.jmapx.core.graph.model.EdgeType;
import io.jmapx.core.graph.model.Evidence;
import io.jmapx.core.graph.model.GraphEdge;
import io.jmapx.core.graph.model.GraphNode;
import io.jmapx.core.graph.model.NodeType;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public class ApplicationGraphCompiler {

    public ApplicationGraph compile(ApplicationModel appModel) {
        List<GraphNode> nodes = new ArrayList<>();
        List<GraphEdge> edges = new ArrayList<>();
        Set<String> nodeIds = new HashSet<>();

        String appId = "app:" + sanitizeId(appModel.name());
        nodes.add(new GraphNode(
                appId,
                NodeType.APPLICATION,
                appModel.name(),
                "",
                Optional.empty(),
                Map.of("artifactType", appModel.applicationType().name())
        ));
        nodeIds.add(appId);

        // Modules / Dependencies
        for (DependencyInfo dep : appModel.dependencies()) {
            String depId = "module:" + sanitizeId(dep.name());
            if (nodeIds.add(depId)) {
                nodes.add(new GraphNode(
                        depId,
                        NodeType.MODULE,
                        dep.name(),
                        "",
                        Optional.of(appId),
                        Map.of("classCount", dep.classesProvided().size(), "containsSplitPackages", dep.containsSplitPackages())
                ));
                edges.add(new GraphEdge("edge:contains:" + appId + "->" + depId, appId, depId, EdgeType.CONTAINS, null, null, Map.of()));
            }
        }

        // Packages
        for (var pkg : appModel.packages()) {
            String pkgId = "package:" + pkg.name();
            if (nodeIds.add(pkgId)) {
                nodes.add(new GraphNode(
                        pkgId,
                        NodeType.PACKAGE,
                        pkg.name().isEmpty() ? "(default)" : pkg.name(),
                        pkg.name(),
                        Optional.of(appId),
                        Map.of("classCount", pkg.classNames().size())
                ));
                edges.add(new GraphEdge("edge:contains:" + appId + "->" + pkgId, appId, pkgId, EdgeType.CONTAINS, null, null, Map.of()));
            }
        }

        // Classes & Methods
        int edgeCounter = 1;
        for (ClassInfo cls : appModel.classes()) {
            String classId = "class:" + cls.className();
            String parentPkgId = "package:" + cls.packageName();

            if (nodeIds.add(classId)) {
                Map<String, Object> attrs = new HashMap<>();
                attrs.put("isInterface", cls.isInterface());
                attrs.put("isRecord", cls.isRecord());
                attrs.put("isEnum", cls.isEnum());
                cls.superClass().ifPresent(sc -> attrs.put("superClass", sc));
                attrs.put("interfaces", cls.interfaces());
                cls.sourceFile().ifPresent(sf -> attrs.put("sourceFile", sf));

                nodes.add(new GraphNode(
                        classId,
                        NodeType.CLASS,
                        simpleClassName(cls.className()),
                        cls.packageName(),
                        Optional.of(parentPkgId),
                        attrs
                ));

                edges.add(new GraphEdge("edge:contains:" + parentPkgId + "->" + classId, parentPkgId, classId, EdgeType.CONTAINS, null, null, Map.of()));

                cls.superClass().ifPresent(sc -> {
                    String superId = "class:" + sc;
                    edges.add(new GraphEdge("edge:extends:" + classId + "->" + superId, classId, superId, EdgeType.EXTENDS, null, null, Map.of()));
                });

                for (String intf : cls.interfaces()) {
                    String intfId = "class:" + intf;
                    edges.add(new GraphEdge("edge:implements:" + classId + "->" + intfId, classId, intfId, EdgeType.IMPLEMENTS, null, null, Map.of()));
                }
            }

            for (MethodInfo m : cls.methods()) {
                String methodId = "method:" + cls.className() + "." + m.name() + m.descriptor();
                if (nodeIds.add(methodId)) {
                    nodes.add(new GraphNode(
                            methodId,
                            NodeType.METHOD,
                            m.name() + m.descriptor(),
                            cls.packageName(),
                            Optional.of(classId),
                            Map.of("returnType", m.returnType(), "parameterTypes", m.parameterTypes())
                    ));
                    edges.add(new GraphEdge("edge:contains:" + classId + "->" + methodId, classId, methodId, EdgeType.CONTAINS, null, null, Map.of()));
                }
            }
        }

        // Method Calls Edges
        for (CallEdge callEdge : appModel.callGraph().edges()) {
            String sourceMethodId = "method:" + callEdge.caller().toCanonicalString();
            String targetMethodId = "method:" + callEdge.callee().toCanonicalString();
            String edgeId = "edge:call:" + (edgeCounter++);

            Evidence evidence = Evidence.forCall(callEdge.callType().name(), callEdge.callee().descriptor());
            edges.add(new GraphEdge(
                    edgeId,
                    sourceMethodId,
                    targetMethodId,
                    EdgeType.CALLS,
                    callEdge.confidence(),
                    evidence,
                    Map.of("callType", callEdge.callType().name())
            ));
        }

        Map<String, Object> metadata = Map.of(
                "applicationName", appModel.name(),
                "applicationType", appModel.applicationType().name(),
                "generatedAt", Instant.now().toString(),
                "summary", Map.of(
                        "totalNodes", nodes.size(),
                        "totalEdges", edges.size(),
                        "totalClasses", appModel.classes().size()
                )
        );

        return new ApplicationGraph("1", metadata, nodes, edges);
    }

    private static String sanitizeId(String name) {
        return name.replaceAll("[^a-zA-Z0-9._-]", "_");
    }

    private static String simpleClassName(String fqcn) {
        int lastDot = fqcn.lastIndexOf('.');
        return lastDot > 0 ? fqcn.substring(lastDot + 1) : fqcn;
    }
}

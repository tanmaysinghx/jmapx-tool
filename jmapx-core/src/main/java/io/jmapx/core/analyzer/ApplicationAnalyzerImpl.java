package io.jmapx.core.analyzer;

import io.jmapx.api.diagnostic.AnalysisDiagnostic;
import io.jmapx.api.graph.CallGraph;
import io.jmapx.api.model.AnnotationInfo;
import io.jmapx.api.model.ApplicationModel;
import io.jmapx.api.model.ArchiveType;
import io.jmapx.api.model.ClassInfo;
import io.jmapx.api.model.DependencyInfo;
import io.jmapx.api.model.FieldInfo;
import io.jmapx.api.model.MethodInfo;
import io.jmapx.api.model.PackageInfo;
import io.jmapx.api.option.AnalysisOptions;
import io.jmapx.bytecode.asm.AsmBytecodeParser;
import io.jmapx.bytecode.model.ParsedClass;
import io.jmapx.bytecode.reader.BytecodeParser;
import io.jmapx.core.archive.DiscoveredClassArtifact;
import io.jmapx.core.archive.SafeArchiveExtractor;
import io.jmapx.core.dependency.DependencyAnalyzer;
import io.jmapx.core.graph.CallGraphBuilder;

import java.io.InputStream;
import java.nio.file.Path;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public class ApplicationAnalyzerImpl {

    private final BytecodeParser bytecodeParser = new AsmBytecodeParser();

    public ApplicationModel analyze(Path path, AnalysisOptions options) {
        String name = path.getFileName().toString();
        ArchiveType type = determineArchiveType(path);

        try {
            SafeArchiveExtractor extractor = new SafeArchiveExtractor(options.archiveLimits());
            List<DiscoveredClassArtifact> artifacts = extractor.extractArtifacts(path);
            List<AnalysisDiagnostic> diagnostics = new ArrayList<>(extractor.getDiagnostics());

            return analyzeDiscoveredArtifacts(name, type, artifacts, diagnostics);
        } catch (Exception e) {
            throw new RuntimeException("Failed to analyze application path: " + path, e);
        }
    }

    public ApplicationModel analyze(InputStream inputStream, AnalysisOptions options) {
        String name = "stream-artifact";
        ArchiveType type = ArchiveType.STREAM;

        try {
            SafeArchiveExtractor extractor = new SafeArchiveExtractor(options.archiveLimits());
            List<DiscoveredClassArtifact> artifacts = extractor.extractArtifacts(inputStream, name);
            List<AnalysisDiagnostic> diagnostics = new ArrayList<>(extractor.getDiagnostics());

            return analyzeDiscoveredArtifacts(name, type, artifacts, diagnostics);
        } catch (Exception e) {
            throw new RuntimeException("Failed to analyze artifact stream", e);
        }
    }

    private ApplicationModel analyzeDiscoveredArtifacts(
            String name,
            ArchiveType type,
            List<DiscoveredClassArtifact> artifacts,
            List<AnalysisDiagnostic> diagnostics
    ) {
        List<ParsedClass> parsedClasses = new ArrayList<>();
        for (DiscoveredClassArtifact artifact : artifacts) {
            bytecodeParser.parseClass(artifact.contentStream(), artifact.originArchive())
                    .ifPresent(parsedClasses::add);
        }

        // Build Call Graph
        CallGraphBuilder callGraphBuilder = new CallGraphBuilder();
        CallGraph callGraph = callGraphBuilder.buildCallGraph(parsedClasses);

        // Analyze Dependencies
        DependencyAnalyzer dependencyAnalyzer = new DependencyAnalyzer();
        DependencyAnalyzer.DependencyAnalysisResult depResult = dependencyAnalyzer.analyzeDependencies(parsedClasses);
        diagnostics.addAll(depResult.diagnostics());

        // Transform ParsedClasses to API ClassInfo records
        List<ClassInfo> classInfos = parsedClasses.stream()
                .map(this::toClassInfo)
                .toList();

        // Build PackageInfo metadata
        List<PackageInfo> packages = buildPackageInfos(classInfos);

        return new SimpleApplicationModel(
                name,
                type,
                classInfos,
                packages,
                depResult.dependencies(),
                callGraph,
                diagnostics
        );
    }

    private ClassInfo toClassInfo(ParsedClass pc) {
        boolean isInterface = Modifier.isInterface(pc.accessFlags());
        boolean isEnum = (pc.accessFlags() & 0x4000) != 0;
        boolean isRecord = (pc.accessFlags() & 0x10000) != 0;

        List<MethodInfo> methods = pc.methods().stream()
                .map(pm -> new MethodInfo(
                        pc.className(),
                        pm.name(),
                        pm.descriptor(),
                        extractReturnType(pm.descriptor()),
                        extractParameterTypes(pm.descriptor()),
                        pm.accessFlags(),
                        pm.annotations().stream().map(pa -> new AnnotationInfo(pa.className(), pa.values())).toList(),
                        pm.callInstructions().stream().map(pci -> new io.jmapx.api.graph.MethodReference(pci.targetOwner(), pci.targetName(), pci.targetDescriptor())).toList()
                ))
                .toList();

        List<FieldInfo> fields = pc.fields().stream()
                .map(pf -> new FieldInfo(
                        pf.name(),
                        pf.descriptor(),
                        descriptorToTypeName(pf.descriptor()),
                        pf.accessFlags(),
                        pf.annotations().stream().map(pa -> new AnnotationInfo(pa.className(), pa.values())).toList()
                ))
                .toList();

        List<AnnotationInfo> annotations = pc.annotations().stream()
                .map(pa -> new AnnotationInfo(pa.className(), pa.values()))
                .toList();

        return new ClassInfo(
                pc.className(),
                pc.packageName(),
                pc.accessFlags(),
                pc.superClass(),
                pc.interfaces(),
                methods,
                fields,
                annotations,
                pc.sourceFile(),
                isInterface,
                isRecord,
                isEnum
        );
    }

    private List<PackageInfo> buildPackageInfos(List<ClassInfo> classes) {
        Map<String, Set<String>> packageClasses = new HashMap<>();
        for (ClassInfo cls : classes) {
            packageClasses.computeIfAbsent(cls.packageName(), k -> new HashSet<>()).add(cls.className());
        }

        List<PackageInfo> result = new ArrayList<>();
        for (Map.Entry<String, Set<String>> entry : packageClasses.entrySet()) {
            result.add(new PackageInfo(entry.getKey(), entry.getValue(), Set.of()));
        }
        return result;
    }

    private ArchiveType determineArchiveType(Path path) {
        String fileName = path.getFileName().toString().toLowerCase();
        if (java.nio.file.Files.isDirectory(path)) return ArchiveType.DIRECTORY;
        if (fileName.endsWith(".war")) return ArchiveType.WAR;
        if (fileName.endsWith(".jar")) return ArchiveType.JAR;
        return ArchiveType.CLASS_FILE;
    }

    private static String extractReturnType(String descriptor) {
        int closeParen = descriptor.indexOf(')');
        return closeParen > 0 ? descriptorToTypeName(descriptor.substring(closeParen + 1)) : "void";
    }

    private static List<String> extractParameterTypes(String descriptor) {
        List<String> params = new ArrayList<>();
        int openParen = descriptor.indexOf('(');
        int closeParen = descriptor.indexOf(')');
        if (openParen >= 0 && closeParen > openParen) {
            String paramDesc = descriptor.substring(openParen + 1, closeParen);
            int i = 0;
            while (i < paramDesc.length()) {
                char c = paramDesc.charAt(i);
                if (c == 'L') {
                    int end = paramDesc.indexOf(';', i);
                    if (end > i) {
                        params.add(descriptorToTypeName(paramDesc.substring(i, end + 1)));
                        i = end + 1;
                    } else {
                        break;
                    }
                } else if (c == '[') {
                    i++;
                } else {
                    params.add(descriptorToTypeName(String.valueOf(c)));
                    i++;
                }
            }
        }
        return params;
    }

    private static String descriptorToTypeName(String desc) {
        if (desc == null || desc.isEmpty()) return "void";
        if (desc.startsWith("L") && desc.endsWith(";")) {
            return desc.substring(1, desc.length() - 1).replace('/', '.');
        }
        return switch (desc) {
            case "V" -> "void";
            case "Z" -> "boolean";
            case "B" -> "byte";
            case "C" -> "char";
            case "S" -> "short";
            case "I" -> "int";
            case "J" -> "long";
            case "F" -> "float";
            case "D" -> "double";
            default -> desc;
        };
    }

    private record SimpleApplicationModel(
            String name,
            ArchiveType applicationType,
            List<ClassInfo> classes,
            List<PackageInfo> packages,
            List<DependencyInfo> dependencies,
            CallGraph callGraph,
            List<AnalysisDiagnostic> diagnostics
    ) implements ApplicationModel {
        @Override
        public Optional<ClassInfo> findClass(String className) {
            return classes.stream().filter(c -> c.className().equals(className)).findFirst();
        }

        @Override
        public List<MethodInfo> findMethod(String className, String methodName) {
            return findClass(className)
                    .map(c -> c.methods().stream().filter(m -> m.name().equals(methodName)).toList())
                    .orElse(List.of());
        }
    }
}

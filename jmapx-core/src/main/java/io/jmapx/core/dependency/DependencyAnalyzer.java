package io.jmapx.core.dependency;

import io.jmapx.api.diagnostic.AnalysisDiagnostic;
import io.jmapx.api.diagnostic.DiagnosticCode;
import io.jmapx.api.diagnostic.DiagnosticLevel;
import io.jmapx.api.model.DependencyInfo;
import io.jmapx.bytecode.model.ParsedClass;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public class DependencyAnalyzer {

    public record DependencyAnalysisResult(
            List<DependencyInfo> dependencies,
            List<AnalysisDiagnostic> diagnostics
    ) {}

    public DependencyAnalysisResult analyzeDependencies(List<ParsedClass> parsedClasses) {
        Map<String, Set<String>> archiveToClasses = new HashMap<>();
        Map<String, Set<String>> classToArchives = new HashMap<>();
        Map<String, Set<String>> packageToArchives = new HashMap<>();

        for (ParsedClass cls : parsedClasses) {
            String origin = cls.originArchive().isEmpty() ? "application-classes" : cls.originArchive();
            archiveToClasses.computeIfAbsent(origin, k -> new HashSet<>()).add(cls.className());
            classToArchives.computeIfAbsent(cls.className(), k -> new HashSet<>()).add(origin);

            if (!cls.packageName().isEmpty()) {
                packageToArchives.computeIfAbsent(cls.packageName(), k -> new HashSet<>()).add(origin);
            }
        }

        List<DependencyInfo> dependencies = new ArrayList<>();
        List<AnalysisDiagnostic> diagnostics = new ArrayList<>();

        for (Map.Entry<String, Set<String>> entry : archiveToClasses.entrySet()) {
            String archiveName = entry.getKey();
            Set<String> classesProvided = entry.getValue();
            Set<String> duplicateClasses = new HashSet<>();
            boolean splitPackages = false;

            for (String clsName : classesProvided) {
                Set<String> origins = classToArchives.get(clsName);
                if (origins != null && origins.size() > 1) {
                    duplicateClasses.add(clsName);
                }
            }

            for (String clsName : classesProvided) {
                int lastDot = clsName.lastIndexOf('.');
                if (lastDot > 0) {
                    String pkg = clsName.substring(0, lastDot);
                    Set<String> pkgOrigins = packageToArchives.get(pkg);
                    if (pkgOrigins != null && pkgOrigins.size() > 1) {
                        splitPackages = true;
                        break;
                    }
                }
            }

            dependencies.add(new DependencyInfo(
                    archiveName,
                    archiveName,
                    classesProvided,
                    duplicateClasses,
                    splitPackages
            ));

            if (!duplicateClasses.isEmpty()) {
                diagnostics.add(new AnalysisDiagnostic(
                        DiagnosticLevel.WARNING,
                        DiagnosticCode.DUPLICATE_CLASS_DEFINITION,
                        "Archive '" + archiveName + "' contains " + duplicateClasses.size() + " duplicate classes defined in other archives.",
                        archiveName,
                        Optional.empty()
                ));
            }

            if (splitPackages) {
                diagnostics.add(new AnalysisDiagnostic(
                        DiagnosticLevel.INFO,
                        DiagnosticCode.SPLIT_PACKAGE_DETECTED,
                        "Archive '" + archiveName + "' shares package space with other artifacts (split package).",
                        archiveName,
                        Optional.empty()
                ));
            }
        }

        return new DependencyAnalysisResult(dependencies, diagnostics);
    }
}

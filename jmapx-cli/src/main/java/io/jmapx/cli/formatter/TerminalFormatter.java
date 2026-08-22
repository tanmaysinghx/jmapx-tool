package io.jmapx.cli.formatter;

import io.jmapx.api.diagnostic.AnalysisDiagnostic;
import io.jmapx.api.model.ApplicationModel;
import io.jmapx.api.model.ClassInfo;
import io.jmapx.api.model.DependencyInfo;

public class TerminalFormatter {

    public static String formatSummary(ApplicationModel app) {
        StringBuilder sb = new StringBuilder();
        sb.append("==================================================\n");
        sb.append("                JMapX Application Intelligence\n");
        sb.append("==================================================\n");
        sb.append("Target Name:        ").append(app.name()).append("\n");
        sb.append("Artifact Type:      ").append(app.applicationType()).append("\n");
        sb.append("Discovered Classes: ").append(app.classes().size()).append("\n");
        sb.append("Packages Count:     ").append(app.packages().size()).append("\n");
        sb.append("Dependencies Count: ").append(app.dependencies().size()).append("\n");
        sb.append("Call Graph Edges:   ").append(app.callGraph().edges().size()).append("\n");
        sb.append("Diagnostics:        ").append(app.diagnostics().size()).append(" warning(s)/error(s)\n");
        sb.append("==================================================\n");

        if (!app.diagnostics().isEmpty()) {
            sb.append("\nDiagnostics Highlights:\n");
            for (AnalysisDiagnostic d : app.diagnostics()) {
                sb.append("  [").append(d.level()).append("] ").append(d.code()).append(": ").append(d.message()).append("\n");
            }
        }
        return sb.toString();
    }

    public static String formatClasses(ApplicationModel app) {
        StringBuilder sb = new StringBuilder();
        sb.append("Discovered Classes (").append(app.classes().size()).append("):\n");
        sb.append(String.format("%-50s %-10s %-30s\n", "Class Name", "Kind", "Package"));
        sb.append("----------------------------------------------------------------------------------\n");

        for (ClassInfo cls : app.classes()) {
            String kind = cls.isInterface() ? "INTERFACE" : cls.isRecord() ? "RECORD" : cls.isEnum() ? "ENUM" : "CLASS";
            sb.append(String.format("%-50s %-10s %-30s\n", truncate(cls.className(), 50), kind, truncate(cls.packageName(), 30)));
        }
        return sb.toString();
    }

    public static String formatDependencies(ApplicationModel app) {
        StringBuilder sb = new StringBuilder();
        sb.append("Discovered Dependencies (").append(app.dependencies().size()).append("):\n");
        sb.append(String.format("%-40s %-15s %-15s\n", "Dependency", "Classes Count", "Duplicates"));
        sb.append("----------------------------------------------------------------------------------\n");

        for (DependencyInfo dep : app.dependencies()) {
            sb.append(String.format("%-40s %-15d %-15d\n", truncate(dep.name(), 40), dep.classesProvided().size(), dep.duplicateClasses().size()));
        }
        return sb.toString();
    }

    public static String formatClassDetail(ClassInfo cls) {
        StringBuilder sb = new StringBuilder();
        sb.append("Class: ").append(cls.className()).append("\n");
        sb.append("Package: ").append(cls.packageName()).append("\n");
        sb.append("Superclass: ").append(cls.superClass().orElse("None")).append("\n");
        sb.append("Interfaces: ").append(cls.interfaces()).append("\n");
        sb.append("Source File: ").append(cls.sourceFile().orElse("Unavailable")).append("\n");
        sb.append("Declared Fields: ").append(cls.fields().size()).append("\n");
        for (var f : cls.fields()) {
            sb.append("  - ").append(f.name()).append(" : ").append(f.type()).append("\n");
        }
        sb.append("Declared Methods: ").append(cls.methods().size()).append("\n");
        for (var m : cls.methods()) {
            sb.append("  - ").append(m.name()).append(m.descriptor()).append(" -> ").append(m.returnType()).append("\n");
        }
        return sb.toString();
    }

    private static String truncate(String text, int max) {
        if (text == null) return "";
        return text.length() > max ? text.substring(0, max - 3) + "..." : text;
    }
}

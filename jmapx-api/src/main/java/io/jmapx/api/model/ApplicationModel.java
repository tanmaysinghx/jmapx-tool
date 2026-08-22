package io.jmapx.api.model;

import io.jmapx.api.diagnostic.AnalysisDiagnostic;
import io.jmapx.api.graph.CallGraph;

import java.util.List;
import java.util.Optional;

/**
 * High-level immutable model representing the complete queryable state of an analyzed Java application.
 */
public interface ApplicationModel {

    /**
     * @return target application or artifact name
     */
    String name();

    /**
     * @return container artifact type (JAR, WAR, DIRECTORY, CLASS_FILE)
     */
    ArchiveType applicationType();

    /**
     * @return list of all analyzed classes
     */
    List<ClassInfo> classes();

    /**
     * @return list of discovered package structures
     */
    List<PackageInfo> packages();

    /**
     * @return list of detected dependencies and library archives
     */
    List<DependencyInfo> dependencies();

    /**
     * @return construct call graph model
     */
    CallGraph callGraph();

    /**
     * @return list of diagnostics, warnings, and non-fatal errors generated during analysis
     */
    List<AnalysisDiagnostic> diagnostics();

    /**
     * Finds class metadata by its fully qualified dot-notation name.
     *
     * @param className fully qualified class name
     * @return Optional containing ClassInfo if found
     */
    Optional<ClassInfo> findClass(String className);

    /**
     * Finds all methods declared under a class matching the given method name.
     *
     * @param className fully qualified class name
     * @param methodName method identifier
     * @return list of matching declared MethodInfo items
     */
    List<MethodInfo> findMethod(String className, String methodName);
}

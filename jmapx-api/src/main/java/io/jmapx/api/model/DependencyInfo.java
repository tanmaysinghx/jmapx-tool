package io.jmapx.api.model;

import java.util.Objects;
import java.util.Set;

/**
 * Immutable metadata representation of a JAR archive or package dependency detected during analysis.
 *
 * @param name name of dependency or library JAR
 * @param originArchive relative path of origin file (e.g. WEB-INF/lib/commons-lang3.jar)
 * @param classesProvided set of fully qualified class names provided by this dependency
 * @param duplicateClasses set of class names provided by this dependency that are also provided elsewhere on the classpath
 * @param containsSplitPackages true if this dependency shares package names with another dependency or application module
 */
public record DependencyInfo(
        String name,
        String originArchive,
        Set<String> classesProvided,
        Set<String> duplicateClasses,
        boolean containsSplitPackages
) {
    public DependencyInfo {
        Objects.requireNonNull(name, "dependency name must not be null");
        Objects.requireNonNull(originArchive, "originArchive must not be null");
        classesProvided = classesProvided == null ? Set.of() : Set.copyOf(classesProvided);
        duplicateClasses = duplicateClasses == null ? Set.of() : Set.copyOf(duplicateClasses);
    }
}

package io.jmapx.api.model;

import java.util.Objects;
import java.util.Set;

/**
 * Immutable metadata representation of a Java package structure in the analyzed application.
 *
 * @param name package dot-separated identifier
 * @param classNames names of classes contained directly in this package
 * @param subpackages names of subpackages under this package hierarchy
 */
public record PackageInfo(
        String name,
        Set<String> classNames,
        Set<String> subpackages
) {
    public PackageInfo {
        Objects.requireNonNull(name, "package name must not be null");
        classNames = classNames == null ? Set.of() : Set.copyOf(classNames);
        subpackages = subpackages == null ? Set.of() : Set.copyOf(subpackages);
    }
}

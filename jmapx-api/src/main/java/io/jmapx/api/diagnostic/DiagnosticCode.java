package io.jmapx.api.diagnostic;

/**
 * Machine-readable diagnostic error/warning codes.
 */
public enum DiagnosticCode {
    /** Target superclass or interface is missing from analyzed scope */
    UNRESOLVED_SUPERTYPE,
    /** Class contains obfuscated identifiers or non-standard instructions */
    OBFUSCATED_BYTECODE,
    /** Dynamic reflection usage detected (e.g. Class.forName or Method.invoke) */
    REFLECTION_DETECTED,
    /** Class file format version exceeds expected JVM release bounds */
    UNSUPPORTED_CLASS_VERSION,
    /** Duplicate class definition present in multiple JAR artifacts */
    DUPLICATE_CLASS_DEFINITION,
    /** Split package detected across multiple dependency JARs */
    SPLIT_PACKAGE_DETECTED,
    /** Archive entry reading failed due to corruption or malformed structure */
    CORRUPT_ARCHIVE_ENTRY,
    /** Archive entry exceeded security resource limits (Zip Bomb defense) */
    RESOURCE_LIMIT_EXCEEDED
}

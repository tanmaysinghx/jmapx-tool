package io.jmapx.api.model;

/**
 * Type of target application container analyzed by JMapX.
 */
public enum ArchiveType {
    /** Plain compiled Java class file (.class) */
    CLASS_FILE,
    /** Java Archive (.jar) */
    JAR,
    /** Web Application Archive (.war) */
    WAR,
    /** Directory containing compiled class files or unpacked archives */
    DIRECTORY,
    /** Input stream of un-named byte artifact */
    STREAM
}

package io.jmapx.api.diagnostic;

/**
 * Diagnostic severity level for analysis notifications.
 */
public enum DiagnosticLevel {
    /** Informational analysis detail */
    INFO,
    /** Warning regarding missing metadata, obfuscation, or dynamic reflection target */
    WARNING,
    /** Recoverable analysis error for a specific malformed entry or corrupted class file */
    ERROR
}

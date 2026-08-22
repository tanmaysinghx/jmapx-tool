package io.jmapx.api.diagnostic;

import java.util.Objects;
import java.util.Optional;

/**
 * Immutable diagnostic record detailing an informational event, warning, or non-fatal error during analysis.
 *
 * @param level severity level (INFO, WARNING, ERROR)
 * @param code machine-readable diagnostic code
 * @param message human-readable diagnostic message
 * @param targetContext class, method, or file path associated with the diagnostic
 * @param cause optional underlying exception message
 */
public record AnalysisDiagnostic(
        DiagnosticLevel level,
        DiagnosticCode code,
        String message,
        String targetContext,
        Optional<String> cause
) {
    public AnalysisDiagnostic {
        Objects.requireNonNull(level, "level must not be null");
        Objects.requireNonNull(code, "code must not be null");
        Objects.requireNonNull(message, "message must not be null");
        Objects.requireNonNull(targetContext, "targetContext must not be null");
        cause = cause == null ? Optional.empty() : cause;
    }
}

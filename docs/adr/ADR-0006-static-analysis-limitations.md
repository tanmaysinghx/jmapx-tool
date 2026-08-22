# ADR-0006: Static Analysis Limitations & Soundness Boundaries

- **Status**: Approved
- **Date**: 2026-08-22
- **Authors**: Senior JVM Architect Team

## Context
Static analysis tool vendors often make unsupported claims, such as marking dependencies as "definitely unused". JMapX prioritizes technical precision and accuracy.

## Decision
1. Diagnostic messages and dependency reports must explicitly state detection boundaries (e.g., "No static references detected during static analysis" instead of "Unused dependency").
2. Dynamic features (reflection, string-based `Class.forName()`, dynamic bytecode generation, bytecode obfuscation) generate `AnalysisDiagnostic` warnings with severity `WARNING` or `INFO`.

## Consequences
- **Positive**: Maintains high developer trust and enterprise credibility.
- **Negative**: Requires careful diagnostic reporting phrasing across SDK and CLI outputs.

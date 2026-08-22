# ADR-0003: Public API / Implementation Separation

- **Status**: Approved
- **Date**: 2026-08-22
- **Authors**: Senior JVM Architect Team

## Context
SDK consumers require backward-compatible, stable interfaces. Internal changes to bytecode libraries (e.g., updating ASM versions) or graph data structures must not break consumer applications.

## Decision
1. All public SDK types reside strictly in `jmapx-api`.
2. The `jmapx-api` artifact has **zero external dependencies**.
3. SDK entry point `JMapX` uses JDK `ServiceLoader` (`JMapXProvider`) to discover the core analyzer implementation at runtime.
4. Internal implementation classes are package-private or isolated in `jmapx-bytecode` and `jmapx-core`.

## Consequences
- **Positive**: Guarantees zero bytecode library coupling for SDK consumers. Enables seamless internal refactoring without breaking public API compatibility.
- **Negative**: Requires SPI registration wire-up via `ServiceLoader`.

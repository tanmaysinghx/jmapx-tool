# ADR-0005: Application Graph Model & Call Confidence

- **Status**: Approved
- **Date**: 2026-08-22
- **Authors**: Senior JVM Architect Team

## Context
A primary feature of JMapX is constructing a queryable call graph and dependency model of a Java application. Static bytecode analysis cannot always determine dynamic polymorphic dispatch or reflection targets at compile time.

## Decision
1. Represent all domain objects (`ClassInfo`, `MethodInfo`, `FieldInfo`, `CallEdge`) as immutable records.
2. Every call edge in `CallGraph` explicitly encodes call instruction opcode (`CallType`: `VIRTUAL`, `INTERFACE`, `STATIC`, `SPECIAL`, `DYNAMIC`) and resolution confidence (`ResolutionConfidence`: `EXACT`, `POSSIBLE`, `UNKNOWN`).

## Resolution Confidence Model
- **`EXACT`**: Monomorphic static call (`invokestatic`), constructor (`invokespecial`), or direct call where only 1 implementation exists in scope.
- **`POSSIBLE`**: Virtual/Interface call with multiple resolved target implementations within the analyzed scope.
- **`UNKNOWN`**: Call target resides in unanalyzed third-party/JDK binary scope outside analysis boundaries.

## Consequences
- **Positive**: Provides honest, precise, and non-deceptive analytical call graph metadata for developers.
- **Negative**: Requires multi-pass hierarchy index resolution in `jmapx-core`.

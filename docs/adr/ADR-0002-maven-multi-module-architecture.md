# ADR-0002: Maven Multi-Module Architecture

- **Status**: Approved
- **Date**: 2026-08-22
- **Authors**: Senior JVM Architect Team

## Context
JMapX needs a build structure that strictly enforces physical boundaries between the public API, bytecode extraction mechanisms, core analysis logic, and CLI tool interfaces.

## Decision
We organize the repository into four distinct Maven submodules:
1. `jmapx-api`: Public interfaces, records, options, and SPI entrypoint contracts. Zero external dependencies.
2. `jmapx-bytecode`: Bytecode parsing engine wrapping OW2 ASM.
3. `jmapx-core`: Application analyzer, archive reader, call graph builder, dependency resolution, framework detection, and JSON exporter.
4. `jmapx-cli`: Command-line executable wrapper built with Picocli.

## Module Dependency Graph
```
        ┌─────────────┐
        │  jmapx-cli  │
        └──────┬──────┘
               │ (CLI entrypoint)
               ▼
        ┌─────────────┐
        │ jmapx-core  │
        └──────┬──────┘
          │    │
          │    ▼
          │  ┌────────────────┐
          │  │ jmapx-bytecode │
          │  └────────────────┘
          ▼
   ┌─────────────┐
   │  jmapx-api  │
   └─────────────┘
```

## Consequences
- **Positive**: Strict compile-time protection against leaking bytecode parser libraries into client applications. Clear component responsibilities.
- **Negative**: Requires explicit multi-module Maven POM maintenance.

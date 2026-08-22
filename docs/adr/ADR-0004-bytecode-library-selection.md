# ADR-0004: Bytecode Library Selection

- **Status**: Approved
- **Date**: 2026-08-22
- **Authors**: Senior JVM Architect Team

## Context
Bytecode analysis requires reading `.class` files safely, accurately, and efficiently across all class file versions (Java 8 up to Java 25 / class file format version 69.0). Candidate libraries included OW2 ASM, Byte Buddy, Apache Commons BCEL, and Javassist.

## Decision
We select **OW2 ASM 9.7+** as the bytecode inspection engine.

## Rationale
1. **Low Footprint & High Performance**: ASM uses an event-based visitor pattern (`ClassVisitor`, `MethodVisitor`) operating directly over `InputStream` streams without allocating heavy object graphs per class.
2. **Java 25 Support**: ASM 9.7+ supports class file version 69.0 (Java 25).
3. **Industry Standard**: Widely maintained, stable, BSD licensed, and used by the JVM toolchain itself.

## Consequences
- **Positive**: Extremely fast scanning; minimal heap consumption during analysis of enterprise WAR archives containing 50,000+ classes.
- **Negative**: Visitor pattern low-level API requires careful visitor adapter architecture inside `jmapx-bytecode`.

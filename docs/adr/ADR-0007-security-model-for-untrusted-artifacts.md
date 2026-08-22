# ADR-0007: Security Model for Untrusted Artifact Analysis

- **Status**: Approved
- **Date**: 2026-08-22
- **Authors**: Senior JVM Architect Team

## Context
Target applications (JARs, WARs, compiled `.class` files) submitted to JMapX must be treated as **untrusted input**. Malicious or malformed artifacts could trigger Zip Bombs, Zip Slip path traversal attacks, Out-of-Memory Denial of Service, or JVM crashes.

## Decision
1. **Never Load or Execute Code**: JMapX static analysis **NEVER** executes application bytecode, initializes classes, or loads `.class` files into `ClassLoader`.
2. **Zip Slip Protection**: All zip/archive entry extraction paths are validated against target destination root prior to stream extraction.
3. **Zip Bomb Limits**: Enforce configurable extraction limits:
   - Default Max File Count: 50,000 files.
   - Default Max Total Uncompressed Bytes: 500 MB.
   - Default Max Compression Ratio: 100:1.
4. **Bytecode Resiliency**: Malformed bytecode encountered during ASM scanning catches low-level parsing exceptions and logs `AnalysisDiagnostic` items without crashing the analysis job.

## Consequences
- **Positive**: Protects developer workstations, CI server workers, and SaaS backends running JMapX against malicious archive attacks.
- **Negative**: Adds validation overhead per entry during archive stream decompression.

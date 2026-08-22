# Changelog

All notable changes to JMapX will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [0.1.0] - 2026-08-22

### Added
- **Java Application Analysis & Mapping Tool Engine**: Bytecode static analysis for Java 8 through 25 bytecode.
- **Canonical Application Graph Model**: Version 1 JSON schema representing 5-level node hierarchies (`APPLICATION`, `MODULE`, `PACKAGE`, `CLASS`, `METHOD`) and polymorphic call edges with confidence scoring.
- **Embedded Server (`jmapx serve`)**: Lightweight JDK HTTP REST server delivering `/api/v1/graph` and serving static web application assets.
- **Interactive Web UI (`jmapx-ui`)**: React 19 + TypeScript + Cytoscape.js canvas rendering engine with progressive disclosure node inspection and live filters.
- **Standalone Runtime Packaging**: `jlink` custom 50MB JDK 25 JRE script, Dockerfile container, Homebrew tap formula (`jmapx.rb`), and automated GitHub Release CI pipeline.
- **Maven Architecture**: Multi-module reactor (`jmapx-api`, `jmapx-bytecode`, `jmapx-core`, `jmapx-server`, `jmapx-cli`).
- **Security Defenses**: Zip Bomb and Zip Slip path traversal defenses for untrusted WAR/JAR binaries.
- **Architecture Documentation**: ADR-0001 through ADR-0007.

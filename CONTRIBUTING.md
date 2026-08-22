# Contributing to JMapX

Thank you for your interest in contributing to **JMapX**! We welcome bug reports, feature suggestions, architectural discussions, and pull requests.

## Architectural Principles & Coding Guidelines

1. **Public API Isolation**: Never leak internal implementation details or ASM library classes into `jmapx-api`.
2. **Immutable Domain Models**: All domain records (`ClassInfo`, `MethodInfo`, `FieldInfo`, etc.) must be immutable and thread-safe.
3. **Java 25 Baseline**: Code must compile cleanly using JDK 25 features.
4. **No Code Execution**: Static analysis MUST NEVER instantiate dynamic `ClassLoader` instances or execute target application bytecode.
5. **Architectural Decisions**: Any non-trivial design change requires a corresponding Architecture Decision Record (ADR) under `docs/adr/`.

## Development Workflow

```bash
# Clone repository
git clone https://github.com/jmapx-tool/jmapx-tool.git
cd jmapx-tool

# Run clean build & test suite
mvn clean test
```

## Pull Request Guidelines

- Ensure unit tests pass for all submodules (`mvn clean test`).
- Keep code clean with zero compiler warnings.
- Provide descriptive commit messages.

# JMapX 🚀

> **Java Application Analysis & Mapping Tool**

[![Build Status](https://github.com/jmapx-tool/jmapx-tool/workflows/CI/badge.svg)](https://github.com/jmapx-tool/jmapx-tool/actions)
[![License](https://img.shields.io/badge/License-Apache_2.0-blue.svg)](LICENSE)
[![Java Baseline](https://img.shields.io/badge/Java-25-orange.svg)](https://jdk.java.net/25/)
[![Docker Image](https://img.shields.io/badge/Docker-ghcr.io-blue.svg)](https://ghcr.io/jmapx-tool/jmapx)

JMapX is an open-source, industry-grade **Java Application Analysis & Mapping Tool** for developers, architects, and engineering teams. It analyzes Java applications at the bytecode level and compiles a structured, queryable **Application Graph**—powering interactive Web maps, CLI analytics, and REST APIs **even when source code is completely unavailable**.

---

## 💡 Architectural Philosophy

```
ANALYSIS ENGINE  ──►  STRUCTURED APPLICATION GRAPH  ──►  INTERACTIVE VISUALIZATION (UI)
```

JMapX does **not** generate static images directly. It produces a canonical, versioned **Application Graph** (Source of Truth) representing:
- Packages, Classes, Records, Interfaces, and Enums
- Method Signature Hierarchy & Parameters
- Polymorphic Static Call Graphs with Confidence Scoring (`EXACT`, `POSSIBLE`, `UNKNOWN`) and Bytecode Evidence
- Inheritance (`EXTENDS`) and Implementation (`IMPLEMENTS`) Relationships
- Archive Containers (`.jar`, `.war`, `.class`, directories) and Dependency Boundaries

---

## 📦 Zero-Configuration Distribution

Users do **NOT** need to configure `JAVA_HOME` or pre-install a specific JDK to use JMapX.

### Homebrew (macOS & Linux)
```bash
brew install jmapx-tool/tap/jmapx
```

### Single Native Binaries
Standalone packages bundled with a lightweight custom JDK 25 runtime (`jlink` ~50 MB):
- **macOS Apple Silicon** (`jmapx-macos-arm64.tar.gz`)
- **macOS Intel** (`jmapx-macos-x64.tar.gz`)
- **Linux x64** (`jmapx-linux-x64.tar.gz`)
- **Linux ARM64** (`jmapx-linux-arm64.tar.gz`)
- **Windows x64** (`jmapx-windows-x64.zip`)

### Docker
```bash
docker run -v $(pwd):/app -p 8080:8080 ghcr.io/jmapx-tool/jmapx serve /app/application.war --port 8080
```

> **Target Analysis Compatibility**: JMapX runs on Java 25 and seamlessly analyzes target bytecode compiled for **Java 8 through Java 25**.

---

## 🌐 Interactive CLI & Web Mapping Workflow (`jmapx serve`)

Launch an interactive, browser-based application map with a single command:

```bash
jmapx serve application.war --port 8080 --open
```

1. Analyzes application bytecode without executing code.
2. Compiles canonical **Application Graph**.
3. Starts embedded HTTP server (`jmapx-server`) on localhost.
4. Opens system default browser displaying the interactive **JMapX Web UI** (`jmapx-ui`).
5. Exposes Graph REST API at `http://localhost:8080/api/v1/graph`.

---

## 🖥️ Command-Line Interface (`jmapx-cli`)

```bash
# Analyze artifact and print summary in terminal
jmapx analyze application.war

# Inspect classes in an artifact
jmapx classes application.jar

# List dependencies, duplicate classes, and split packages
jmapx dependencies application.jar

# Inspect specific class or method details
jmapx inspect application.jar --class com.example.CustomerService

# Export versioned graph JSON schema (Schema v1)
jmapx export application.war --format json --output application-graph.json
```

---

## 📊 Versioned Graph JSON Schema (`v1`)

```json
{
  "schemaVersion": "1",
  "metadata": {
    "applicationName": "customer-service.war",
    "applicationType": "WAR",
    "summary": { "totalNodes": 1420, "totalEdges": 3890, "totalClasses": 340 }
  },
  "nodes": [
    {
      "id": "class:com.example.CustomerController",
      "type": "CLASS",
      "label": "CustomerController",
      "package": "com.example",
      "parent": "package:com.example",
      "attributes": { "isRecord": false, "sourceFile": "CustomerController.java" }
    }
  ],
  "edges": [
    {
      "id": "edge:call:1042",
      "source": "method:com.example.CustomerController.create",
      "target": "method:com.example.CustomerService.saveCustomer",
      "type": "CALLS",
      "confidence": "EXACT",
      "evidence": { "opcode": "INVOKEVIRTUAL", "descriptor": "(Lcom/example/Customer;)V" }
    }
  ]
}
```

---

## 🏗️ Repository Architecture

```
jmapx-tool/
├── jmapx-api/          # SDK domain contracts & JMapX facade
├── jmapx-bytecode/     # OW2 ASM 9.9.1 bytecode parsing engine (Java 25 support)
├── jmapx-core/         # SafeArchiveExtractor, CallGraphBuilder, ApplicationGraphCompiler, Exporters
├── jmapx-server/       # Embedded JDK HTTP REST server & Web UI asset host
├── jmapx-cli/          # Command-line interface powered by Picocli
├── jmapx-ui/           # Interactive Web UI (React 19 + TypeScript + Vite + Cytoscape.js)
├── distribution/       # jlink JRE build script (50MB bundle), Dockerfile, Homebrew tap formula
└── test-apps/          # Real test fixtures
```

---

## 🛡️ Security Model

JMapX treats all analyzed binaries as **untrusted input**:
- **Zero Bytecode Execution**: Pure static stream parsing via OW2 ASM. Zero `ClassLoader` instantiation or `Class.forName()`.
- **Zip Bomb Defenses**: Ceilings on uncompressed byte size (500MB max), max entries (50,000 files), and compression ratios (100:1 max).
- **Zip Slip Defense**: Strict path traversal validation preventing extract location escape.

---

## 📄 License

JMapX is released under the [Apache License 2.0](LICENSE).

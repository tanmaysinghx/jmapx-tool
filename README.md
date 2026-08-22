# JMapX 🚀

> **Java Application Intelligence SDK & Developer Tool**

[![Build Status](https://github.com/jmapx-tool/jmapx-tool/workflows/CI/badge.svg)](https://github.com/jmapx-tool/jmapx-tool/actions)
[![License](https://img.shields.io/badge/License-Apache_2.0-blue.svg)](LICENSE)
[![Java Baseline](https://img.shields.io/badge/Java-25-orange.svg)](https://jdk.java.net/25/)

JMapX is an open-source, industry-grade Java application intelligence SDK and developer tool. It analyzes Java applications at the bytecode level and progressively provides a complete, queryable model of the application's packages, classes, methods, inheritance, call graphs, frameworks, and dependencies—**even when source code is completely unavailable**.

---

## 💡 What is JMapX?

JMapX is **NOT**:
- ❌ A vulnerability scanner / CVE database (e.g. Snyk/Veracode)
- ❌ Merely a dynamic diagram generator or bytecode viewer
- ❌ Merely a dependency checker

JMapX **IS**:
- ✅ **A Java Application Intelligence SDK.**
- ✅ An engine to understand **how a Java application is built and how it behaves** without executing untrusted bytecode or requiring source code.

---

## 🛠️ Supported Artifacts

- Plain Java Applications (`.class`, `.jar`, directory trees)
- Legacy & Modern Java Applications (Java 8 up to Java 25)
- Web Application Archives (`.war` containing `WEB-INF/classes` & `WEB-INF/lib`)
- Third-Party & Vendor JARs

---

## 🚀 Programmatic SDK Usage (`jmapx-api`)

```java
import io.jmapx.api.JMapX;
import io.jmapx.api.model.ApplicationModel;
import io.jmapx.api.graph.CallGraph;
import java.nio.file.Path;

public class SDKQuickstart {
    public static void main(String[] args) {
        // Analyze any JAR or WAR artifact safely
        ApplicationModel app = JMapX.analyze(Path.of("application.war"));

        System.out.println("Application Name: " + app.name());
        System.out.println("Discovered Classes: " + app.classes().size());

        // Find specific class info
        app.findClass("com.example.CustomerService").ifPresent(cls -> {
            System.out.println("Superclass: " + cls.superClass().orElse("None"));
            System.out.println("Interfaces: " + cls.interfaces());
        });

        // Query static call graph with explicit confidence
        CallGraph callGraph = app.callGraph();
        System.out.println("Total Call Edges: " + callGraph.edges().size());
    }
}
```

---

## 🖥️ Command-Line Interface (`jmapx-cli`)

```bash
# Analyze a JAR or WAR artifact
jmapx analyze application.war

# Inspect classes in an artifact
jmapx classes application.jar

# List application dependencies and detected split packages / duplicates
jmapx dependencies application.jar

# Inspect a specific class
jmapx inspect application.jar --class com.example.CustomerService

# Export versioned JSON representation (Schema v1)
jmapx export application.war --format json --output analysis.json
```

---

## 🏗️ Architecture & Modules

```
jmapx-tool/
├── jmapx-api        # Zero-dependency public SDK domain contracts & JMapX facade
├── jmapx-bytecode   # Bytecode parser engine using OW2 ASM 9.7+
├── jmapx-core       # Archive readers, graph resolution, dependency analysis & export
└── jmapx-cli        # Terminal user interface powered by Picocli
```

---

## 🛡️ Security Model

JMapX treats all analyzed artifacts as **untrusted input**:
- Zero code execution / zero `ClassLoader` instantiation.
- Built-in Zip Bomb protections (max 50,000 files, max 500MB uncompressed limit, 100:1 max ratio).
- Zip Slip path traversal defenses.

---

## 📄 License

JMapX is released under the [Apache License 2.0](LICENSE).
# jmapx-tool

package io.jmapx.api;

import io.jmapx.api.model.ApplicationModel;
import io.jmapx.api.option.AnalysisOptions;
import io.jmapx.api.spi.JMapXProvider;

import java.io.InputStream;
import java.nio.file.Path;
import java.util.Objects;
import java.util.ServiceLoader;

/**
 * Public facade and main entrypoint for the JMapX Application Intelligence SDK.
 *
 * <p>Example usage:</p>
 * <pre>{@code
 * ApplicationModel app = JMapX.analyze(Path.of("application.war"));
 * System.out.println("Discovered classes: " + app.classes().size());
 * }</pre>
 */
public final class JMapX {

    private JMapX() {
        // Enforce utility non-instantiability
    }

    /**
     * Analyzes a target Java application archive (JAR, WAR) or class directory path using default options.
     *
     * @param path target artifact path
     * @return constructed immutable application model
     */
    public static ApplicationModel analyze(Path path) {
        return analyze(path, AnalysisOptions.defaults());
    }

    /**
     * Analyzes a target Java application artifact path with custom options.
     *
     * @param path target artifact path
     * @param options analysis options
     * @return constructed immutable application model
     */
    public static ApplicationModel analyze(Path path, AnalysisOptions options) {
        Objects.requireNonNull(path, "path must not be null");
        Objects.requireNonNull(options, "options must not be null");
        return loadProvider().analyze(path, options);
    }

    /**
     * Analyzes an input stream containing artifact bytes with custom options.
     *
     * @param inputStream artifact input stream
     * @param options analysis options
     * @return constructed immutable application model
     */
    public static ApplicationModel analyze(InputStream inputStream, AnalysisOptions options) {
        Objects.requireNonNull(inputStream, "inputStream must not be null");
        Objects.requireNonNull(options, "options must not be null");
        return loadProvider().analyze(inputStream, options);
    }

    private static JMapXProvider loadProvider() {
        return ServiceLoader.load(JMapXProvider.class)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "No JMapXProvider implementation found on the classpath. Ensure jmapx-core is included as a dependency."));
    }
}

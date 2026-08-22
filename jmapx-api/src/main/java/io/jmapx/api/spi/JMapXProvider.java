package io.jmapx.api.spi;

import io.jmapx.api.model.ApplicationModel;
import io.jmapx.api.option.AnalysisOptions;

import java.io.InputStream;
import java.nio.file.Path;

/**
 * Service Provider Interface (SPI) implemented by {@code jmapx-core}.
 * Loaded dynamically using JDK {@link java.util.ServiceLoader}.
 */
public interface JMapXProvider {

    /**
     * Analyzes a target application artifact or folder at the given file path.
     *
     * @param path target file or directory path
     * @param options analysis settings and limits
     * @return constructed application model
     */
    ApplicationModel analyze(Path path, AnalysisOptions options);

    /**
     * Analyzes a stream containing a Java archive or class file.
     *
     * @param inputStream stream of artifact bytes
     * @param options analysis settings and limits
     * @return constructed application model
     */
    ApplicationModel analyze(InputStream inputStream, AnalysisOptions options);
}

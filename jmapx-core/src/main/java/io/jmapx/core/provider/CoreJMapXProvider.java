package io.jmapx.core.provider;

import io.jmapx.api.model.ApplicationModel;
import io.jmapx.api.option.AnalysisOptions;
import io.jmapx.api.spi.JMapXProvider;
import io.jmapx.core.analyzer.ApplicationAnalyzerImpl;

import java.io.InputStream;
import java.nio.file.Path;

public class CoreJMapXProvider implements JMapXProvider {

    private final ApplicationAnalyzerImpl analyzer = new ApplicationAnalyzerImpl();

    @Override
    public ApplicationModel analyze(Path path, AnalysisOptions options) {
        return analyzer.analyze(path, options);
    }

    @Override
    public ApplicationModel analyze(InputStream inputStream, AnalysisOptions options) {
        return analyzer.analyze(inputStream, options);
    }
}

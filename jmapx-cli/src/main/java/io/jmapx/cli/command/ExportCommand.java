package io.jmapx.cli.command;

import io.jmapx.api.JMapX;
import io.jmapx.api.model.ApplicationModel;
import io.jmapx.core.export.JsonModelExporter;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;

import java.io.FileOutputStream;
import java.io.OutputStream;
import java.nio.file.Path;
import java.util.concurrent.Callable;

@Command(name = "export", description = "Exports analysis results into structured versioned JSON format")
public class ExportCommand implements Callable<Integer> {

    @Parameters(index = "0", description = "Path to application artifact (.jar, .war, .class, or directory)")
    private Path artifactPath;

    @Option(names = {"--format", "-f"}, defaultValue = "json", description = "Export format (default: json)")
    private String format;

    @Option(names = {"--output", "-o"}, description = "Output file path (default: stdout)")
    private Path outputPath;

    @Override
    public Integer call() {
        try {
            ApplicationModel model = JMapX.analyze(artifactPath);
            JsonModelExporter exporter = new JsonModelExporter();

            if (outputPath != null) {
                try (OutputStream os = new FileOutputStream(outputPath.toFile())) {
                    exporter.exportToJson(model, os);
                }
                System.out.println("Successfully exported analysis JSON schema v1 to: " + outputPath);
            } else {
                System.out.println(exporter.exportToJson(model));
            }
            return 0;
        } catch (Exception e) {
            System.err.println("Error exporting analysis: " + e.getMessage());
            return 1;
        }
    }
}

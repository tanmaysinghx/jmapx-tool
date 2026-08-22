package io.jmapx.cli.command;

import io.jmapx.api.JMapX;
import io.jmapx.api.model.ApplicationModel;
import io.jmapx.cli.formatter.TerminalFormatter;
import picocli.CommandLine.Command;
import picocli.CommandLine.Parameters;

import java.nio.file.Path;
import java.util.concurrent.Callable;

@Command(name = "analyze", description = "Analyzes a target Java application artifact (JAR, WAR, Class) or folder")
public class AnalyzeCommand implements Callable<Integer> {

    @Parameters(index = "0", description = "Path to application artifact (.jar, .war, .class, or directory)")
    private Path artifactPath;

    @Override
    public Integer call() {
        try {
            ApplicationModel model = JMapX.analyze(artifactPath);
            System.out.println(TerminalFormatter.formatSummary(model));
            return 0;
        } catch (Exception e) {
            System.err.println("Error analyzing application: " + e.getMessage());
            return 1;
        }
    }
}

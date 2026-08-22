package io.jmapx.cli.command;

import io.jmapx.api.JMapX;
import io.jmapx.api.model.ApplicationModel;
import io.jmapx.cli.formatter.TerminalFormatter;
import picocli.CommandLine.Command;
import picocli.CommandLine.Parameters;

import java.nio.file.Path;
import java.util.concurrent.Callable;

@Command(name = "dependencies", description = "Analyzes and lists dependency archives and duplicate class warnings")
public class DependenciesCommand implements Callable<Integer> {

    @Parameters(index = "0", description = "Path to application artifact (.jar, .war, .class, or directory)")
    private Path artifactPath;

    @Override
    public Integer call() {
        try {
            ApplicationModel model = JMapX.analyze(artifactPath);
            System.out.println(TerminalFormatter.formatDependencies(model));
            return 0;
        } catch (Exception e) {
            System.err.println("Error analyzing dependencies: " + e.getMessage());
            return 1;
        }
    }
}

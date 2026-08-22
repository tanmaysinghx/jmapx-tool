package io.jmapx.cli.command;

import io.jmapx.api.JMapX;
import io.jmapx.api.model.ApplicationModel;
import io.jmapx.api.model.ClassInfo;
import io.jmapx.cli.formatter.TerminalFormatter;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;

import java.nio.file.Path;
import java.util.Optional;
import java.util.concurrent.Callable;

@Command(name = "inspect", description = "Inspects details of a specific class inside the artifact")
public class InspectCommand implements Callable<Integer> {

    @Parameters(index = "0", description = "Path to application artifact (.jar, .war, .class, or directory)")
    private Path artifactPath;

    @Option(names = {"--class", "-c"}, required = true, description = "Fully qualified class name (e.g. com.example.CustomerService)")
    private String className;

    @Override
    public Integer call() {
        try {
            ApplicationModel model = JMapX.analyze(artifactPath);
            Optional<ClassInfo> classInfo = model.findClass(className);

            if (classInfo.isPresent()) {
                System.out.println(TerminalFormatter.formatClassDetail(classInfo.get()));
                return 0;
            } else {
                System.err.println("Class not found in analyzed artifact: " + className);
                return 1;
            }
        } catch (Exception e) {
            System.err.println("Error inspecting class: " + e.getMessage());
            return 1;
        }
    }
}

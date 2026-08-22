package io.jmapx.cli;

import io.jmapx.cli.command.AnalyzeCommand;
import io.jmapx.cli.command.ClassesCommand;
import io.jmapx.cli.command.DependenciesCommand;
import io.jmapx.cli.command.ExportCommand;
import io.jmapx.cli.command.InspectCommand;
import io.jmapx.cli.command.ServeCommand;
import picocli.CommandLine;
import picocli.CommandLine.Command;

@Command(
        name = "jmapx",
        mixinStandardHelpOptions = true,
        version = "JMapX 0.1.0-SNAPSHOT (Java 25)",
        description = "JMapX - Java Application Intelligence SDK & Developer Tool",
        subcommands = {
                AnalyzeCommand.class,
                ClassesCommand.class,
                DependenciesCommand.class,
                InspectCommand.class,
                ExportCommand.class,
                ServeCommand.class
        }
)
public class JMapXCli implements Runnable {

    @Override
    public void run() {
        CommandLine.usage(this, System.out);
    }

    public static void main(String[] args) {
        int exitCode = new CommandLine(new JMapXCli()).execute(args);
        System.exit(exitCode);
    }
}

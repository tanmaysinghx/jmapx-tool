package io.jmapx.cli.command;

import io.jmapx.server.JMapXServer;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;

import java.nio.file.Path;
import java.util.concurrent.Callable;

@Command(name = "serve", description = "Analyzes application artifact, starts embedded HTTP server, and serves interactive graph UI")
public class ServeCommand implements Callable<Integer> {

    @Parameters(index = "0", description = "Path to application artifact (.jar, .war, .class, or directory)")
    private Path artifactPath;

    @Option(names = {"--port", "-p"}, defaultValue = "8080", description = "HTTP server port (default: 8080)")
    private int port;

    @Option(names = {"--open", "-o"}, defaultValue = "false", description = "Automatically open system default browser")
    private boolean openBrowser;

    @Override
    public Integer call() {
        try {
            JMapXServer server = new JMapXServer(artifactPath, port, openBrowser);
            server.start();

            // Keep alive
            Thread.currentThread().join();
            return 0;
        } catch (Exception e) {
            System.err.println("Error running JMapX server: " + e.getMessage());
            return 1;
        }
    }
}

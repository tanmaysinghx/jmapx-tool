package io.jmapx.example;

import io.jmapx.api.JMapX;
import io.jmapx.api.model.ApplicationModel;

import java.nio.file.Path;

public class ExampleApp {
    public static void main(String[] args) {
        if (args.length == 0) {
            System.out.println("Usage: java ExampleApp <path-to-jar-or-war>");
            return;
        }

        Path artifactPath = Path.of(args[0]);
        ApplicationModel model = JMapX.analyze(artifactPath);

        System.out.println("Analyzed application: " + model.name());
        System.out.println("Artifact type: " + model.applicationType());
        System.out.println("Discovered " + model.classes().size() + " classes.");
        System.out.println("Call Graph Edge Count: " + model.callGraph().edges().size());
    }
}

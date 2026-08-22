package io.jmapx.core.framework;

import io.jmapx.bytecode.model.ParsedAnnotation;
import io.jmapx.bytecode.model.ParsedClass;

import java.util.ArrayList;
import java.util.List;

public class ServletDetector implements FrameworkDetector {

    @Override
    public List<FrameworkEvidence> detectFrameworks(List<ParsedClass> parsedClasses) {
        List<String> evidence = new ArrayList<>();

        for (ParsedClass cls : parsedClasses) {
            for (String intf : cls.interfaces()) {
                if (intf.contains("Servlet")) {
                    evidence.add("Class " + cls.className() + " implements Servlet interface: " + intf);
                }
            }
            for (ParsedAnnotation ann : cls.annotations()) {
                if (ann.className().contains("WebServlet") || ann.className().contains("WebFilter")) {
                    evidence.add("Discovered Servlet annotation @" + ann.className() + " on " + cls.className());
                }
            }
        }

        if (!evidence.isEmpty()) {
            return List.of(new FrameworkEvidence("Java Servlet API", "HIGH", List.copyOf(evidence)));
        }
        return List.of();
    }
}

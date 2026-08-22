package io.jmapx.core.framework;

import io.jmapx.bytecode.model.ParsedAnnotation;
import io.jmapx.bytecode.model.ParsedClass;

import java.util.ArrayList;
import java.util.List;

public class SpringDetector implements FrameworkDetector {

    @Override
    public List<FrameworkEvidence> detectFrameworks(List<ParsedClass> parsedClasses) {
        List<String> evidence = new ArrayList<>();

        for (ParsedClass cls : parsedClasses) {
            for (ParsedAnnotation ann : cls.annotations()) {
                if (ann.className().contains("org.springframework.stereotype") ||
                    ann.className().contains("org.springframework.web.bind.annotation") ||
                    ann.className().contains("org.springframework.boot")) {
                    evidence.add("Discovered Spring annotation @" + ann.className() + " on " + cls.className());
                }
            }
        }

        if (!evidence.isEmpty()) {
            return List.of(new FrameworkEvidence("Spring Framework", "HIGH", List.copyOf(evidence)));
        }
        return List.of();
    }
}

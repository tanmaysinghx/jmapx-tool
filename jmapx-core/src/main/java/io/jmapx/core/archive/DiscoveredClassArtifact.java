package io.jmapx.core.archive;

import java.io.InputStream;

public record DiscoveredClassArtifact(
        String relativePath,
        String originArchive,
        InputStream contentStream
) {}

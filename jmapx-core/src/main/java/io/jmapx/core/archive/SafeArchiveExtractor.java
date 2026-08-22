package io.jmapx.core.archive;

import io.jmapx.api.diagnostic.AnalysisDiagnostic;
import io.jmapx.api.diagnostic.DiagnosticCode;
import io.jmapx.api.diagnostic.DiagnosticLevel;
import io.jmapx.api.option.ArchiveLimits;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

public class SafeArchiveExtractor {

    private final ArchiveLimits limits;
    private final List<AnalysisDiagnostic> diagnostics = new ArrayList<>();

    public SafeArchiveExtractor(ArchiveLimits limits) {
        this.limits = limits != null ? limits : ArchiveLimits.defaults();
    }

    public List<AnalysisDiagnostic> getDiagnostics() {
        return List.copyOf(diagnostics);
    }

    public List<DiscoveredClassArtifact> extractArtifacts(Path path) throws IOException {
        List<DiscoveredClassArtifact> result = new ArrayList<>();

        if (Files.isDirectory(path)) {
            scanDirectory(path, path, result);
        } else if (path.toString().endsWith(".jar") || path.toString().endsWith(".war") || path.toString().endsWith(".zip")) {
            try (InputStream fis = Files.newInputStream(path)) {
                scanArchiveStream(fis, path.getFileName().toString(), "", result);
            }
        } else if (path.toString().endsWith(".class")) {
            byte[] bytes = Files.readAllBytes(path);
            result.add(new DiscoveredClassArtifact(path.getFileName().toString(), path.getFileName().toString(), new ByteArrayInputStream(bytes)));
        }

        return result;
    }

    public List<DiscoveredClassArtifact> extractArtifacts(InputStream stream, String originName) throws IOException {
        List<DiscoveredClassArtifact> result = new ArrayList<>();
        scanArchiveStream(stream, originName, "", result);
        return result;
    }

    private void scanDirectory(Path root, Path current, List<DiscoveredClassArtifact> result) throws IOException {
        try (var stream = Files.newDirectoryStream(current)) {
            for (Path entry : stream) {
                if (Files.isDirectory(entry)) {
                    scanDirectory(root, entry, result);
                } else if (entry.toString().endsWith(".class")) {
                    String relative = root.relativize(entry).toString();
                    byte[] bytes = Files.readAllBytes(entry);
                    result.add(new DiscoveredClassArtifact(relative, root.getFileName().toString(), new ByteArrayInputStream(bytes)));
                } else if (entry.toString().endsWith(".jar")) {
                    String relative = root.relativize(entry).toString();
                    try (InputStream fis = Files.newInputStream(entry)) {
                        scanArchiveStream(fis, relative, relative, result);
                    }
                }
            }
        }
    }

    private void scanArchiveStream(InputStream stream, String archiveName, String parentPath, List<DiscoveredClassArtifact> result) throws IOException {
        ZipInputStream zip = new ZipInputStream(stream);
        ZipEntry entry;

        int fileCount = 0;
        long totalUncompressedBytes = 0;

        while ((entry = zip.getNextEntry()) != null) {
            String name = entry.getName();

            // Zip Slip path traversal defense
            if (name.contains("..") || name.startsWith("/")) {
                diagnostics.add(new AnalysisDiagnostic(
                        DiagnosticLevel.WARNING,
                        DiagnosticCode.CORRUPT_ARCHIVE_ENTRY,
                        "Suspicious path traversal entry skipped: " + name,
                        archiveName,
                        Optional.empty()
                ));
                continue;
            }

            fileCount++;
            if (fileCount > limits.maxFiles()) {
                diagnostics.add(new AnalysisDiagnostic(
                        DiagnosticLevel.ERROR,
                        DiagnosticCode.RESOURCE_LIMIT_EXCEEDED,
                        "Archive exceeded maximum file count limit (" + limits.maxFiles() + ")",
                        archiveName,
                        Optional.empty()
                ));
                break;
            }

            if (entry.isDirectory()) {
                continue;
            }

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            int len;
            long entryUncompressedBytes = 0;

            while ((len = zip.read(buffer)) > 0) {
                entryUncompressedBytes += len;
                totalUncompressedBytes += len;
                baos.write(buffer, 0, len);

                if (totalUncompressedBytes > limits.maxUncompressedBytes()) {
                    diagnostics.add(new AnalysisDiagnostic(
                            DiagnosticLevel.ERROR,
                            DiagnosticCode.RESOURCE_LIMIT_EXCEEDED,
                            "Archive exceeded maximum uncompressed size ceiling (" + limits.maxUncompressedBytes() + " bytes)",
                            archiveName,
                            Optional.empty()
                    ));
                    return;
                }
            }

            byte[] bytes = baos.toByteArray();
            String fullPath = parentPath.isEmpty() ? name : parentPath + "!/" + name;

            if (name.endsWith(".class")) {
                result.add(new DiscoveredClassArtifact(fullPath, archiveName, new ByteArrayInputStream(bytes)));
            } else if (name.endsWith(".jar") && (name.contains("WEB-INF/lib/") || parentPath.isEmpty())) {
                // Nested JAR in WAR
                scanArchiveStream(new ByteArrayInputStream(bytes), name, fullPath, result);
            }
        }
    }
}

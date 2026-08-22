package io.jmapx.api.option;

/**
 * Security and resource ceiling configuration for analyzing untrusted archives.
 *
 * @param maxFiles maximum allowed total files in an archive (default: 50,000)
 * @param maxUncompressedBytes maximum allowed total extracted uncompressed bytes (default: 500 MB)
 * @param maxCompressionRatio maximum allowed compression expansion ratio (default: 100:1)
 */
public record ArchiveLimits(
        int maxFiles,
        long maxUncompressedBytes,
        double maxCompressionRatio
) {
    public static ArchiveLimits defaults() {
        return new ArchiveLimits(50_000, 524_288_000L, 100.0);
    }
}

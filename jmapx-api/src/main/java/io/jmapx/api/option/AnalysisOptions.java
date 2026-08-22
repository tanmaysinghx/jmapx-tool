package io.jmapx.api.option;

import java.util.Objects;

/**
 * Immutable configuration options for controlling JMapX analysis depth, parallelism, and security ceilings.
 *
 * @param parallelism parallel scanning thread count (0 = auto-detect CPU cores)
 * @param includeThirdPartyDependencies whether to scan inside WEB-INF/lib or nested third-party library JARs
 * @param archiveLimits security extraction limits against Zip Bombs
 */
public record AnalysisOptions(
        int parallelism,
        boolean includeThirdPartyDependencies,
        ArchiveLimits archiveLimits
) {
    public AnalysisOptions {
        Objects.requireNonNull(archiveLimits, "archiveLimits must not be null");
    }

    public static AnalysisOptions defaults() {
        return new AnalysisOptions(
                Math.max(1, Runtime.getRuntime().availableProcessors()),
                true,
                ArchiveLimits.defaults()
        );
    }
}

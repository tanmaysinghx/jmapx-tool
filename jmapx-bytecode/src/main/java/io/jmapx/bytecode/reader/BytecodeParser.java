package io.jmapx.bytecode.reader;

import io.jmapx.bytecode.model.ParsedClass;

import java.io.InputStream;
import java.util.Optional;

/**
 * Parser contract for extracting structured class metadata from raw bytecode streams.
 */
public interface BytecodeParser {

    /**
     * Parses a class file stream and returns structured metadata.
     *
     * @param inputStream raw class file stream
     * @param originArchive identifier for origin container (e.g. filename.jar)
     * @return Optional containing ParsedClass if parsing succeeds
     */
    Optional<ParsedClass> parseClass(InputStream inputStream, String originArchive);
}

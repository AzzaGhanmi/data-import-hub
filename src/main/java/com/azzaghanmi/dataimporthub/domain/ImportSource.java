package com.azzaghanmi.dataimporthub.domain;

import com.azzaghanmi.dataimporthub.exception.UnsupportedFileException;

import java.util.Locale;

/**
 * An uploaded file waiting to be imported.
 *
 * <p>Java 21 – <b>sealed interface</b>: only {@link CsvSource} and {@link JsonSource}
 * may implement it, so the compiler knows every possible kind of source.</p>
 */
public sealed interface ImportSource permits CsvSource, JsonSource {

    String fileName();

    String content();

    /**
     * Builds the right source type from the file extension.
     *
     * @throws UnsupportedFileException if the extension is not .csv or .json
     */
    static ImportSource of(String fileName, String content) {
        if (fileName == null || fileName.isBlank()) {
            throw new UnsupportedFileException(fileName, "the file has no name");
        }
        String lowerName = fileName.toLowerCase(Locale.ROOT);
        if (lowerName.endsWith(".csv")) {
            return new CsvSource(fileName, content, detectDelimiter(content));
        }
        if (lowerName.endsWith(".json")) {
            return new JsonSource(fileName, content);
        }
        throw new UnsupportedFileException(fileName, "only .csv and .json files are supported");
    }

    /**
     * Java 21 – <b>record patterns</b> in a switch.
     * No {@code default} branch is needed: the interface is sealed, so the switch is exhaustive.
     * The {@code _} (unnamed pattern) ignores the components we do not need.
     */
    default FileFormat format() {
        return switch (this) {
            case CsvSource(_, _, _) -> FileFormat.CSV;
            case JsonSource(_, _) -> FileFormat.JSON;
        };
    }

    /** Chooses ';' when the header line contains more semicolons than commas. */
    private static char detectDelimiter(String content) {
        if (content == null || content.isBlank()) {
            return ',';
        }
        String header = content.lines().findFirst().orElse("");
        long semicolons = header.chars().filter(c -> c == ';').count();
        long commas = header.chars().filter(c -> c == ',').count();
        return semicolons > commas ? ';' : ',';
    }
}

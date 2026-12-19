package com.azzaghanmi.dataimporthub.parser;

import com.azzaghanmi.dataimporthub.domain.FileFormat;
import com.azzaghanmi.dataimporthub.domain.ImportSource;
import com.azzaghanmi.dataimporthub.exception.UnsupportedFileException;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Finds the parser that matches a source.
 *
 * <p>Spring injects the list of ALL {@link FileParser} beans (Dependency Injection).
 * Adding a new parser class is enough: this registry does not change (OCP).</p>
 */
@Component
public class ParserRegistry {

    private final Map<FileFormat, FileParser> parsers = new EnumMap<>(FileFormat.class);

    public ParserRegistry(List<FileParser> availableParsers) {
        for (FileParser parser : availableParsers) {
            FileParser previous = parsers.putIfAbsent(parser.supportedFormat(), parser);
            if (previous != null) {
                throw new IllegalStateException("Two parsers registered for " + parser.supportedFormat());
            }
        }
    }

    public FileParser parserFor(ImportSource source) {
        FileParser parser = parsers.get(source.format());
        if (parser == null) {
            throw new UnsupportedFileException(source.fileName(), "no parser registered for " + source.format());
        }
        return parser;
    }
}

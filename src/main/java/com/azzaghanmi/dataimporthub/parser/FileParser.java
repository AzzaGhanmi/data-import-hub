package com.azzaghanmi.dataimporthub.parser;

import com.azzaghanmi.dataimporthub.domain.FileFormat;
import com.azzaghanmi.dataimporthub.domain.ImportSource;
import com.azzaghanmi.dataimporthub.domain.ParseOutcome;

import java.util.List;

/**
 * Contract of every file parser.
 *
 * <p>SOLID:</p>
 * <ul>
 *   <li><b>OCP</b> – to support a new format (XML, Parquet...) we add a new class
 *       implementing this interface; no existing class is modified.</li>
 *   <li><b>ISP</b> – the interface is small: only what a parser really needs.</li>
 *   <li><b>LSP</b> – every implementation can replace another one in {@link ParserRegistry}.</li>
 * </ul>
 */
public interface FileParser {

    /** @return the format this parser can read */
    FileFormat supportedFormat();

    /**
     * Parses the whole file.
     *
     * @return one outcome per data row (accepted or rejected)
     */
    List<ParseOutcome> parse(ImportSource source);
}

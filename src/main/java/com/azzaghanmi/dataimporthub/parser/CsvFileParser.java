package com.azzaghanmi.dataimporthub.parser;

// Java 25 – Module Import Declarations (JEP 511):
// one line imports every package exported by java.base (java.util, java.lang...).
import module java.base;

import com.azzaghanmi.dataimporthub.domain.CsvSource;
import com.azzaghanmi.dataimporthub.domain.FileFormat;
import com.azzaghanmi.dataimporthub.domain.ImportContext;
import com.azzaghanmi.dataimporthub.domain.ImportSource;
import com.azzaghanmi.dataimporthub.domain.ParseOutcome;
import com.azzaghanmi.dataimporthub.domain.ParseOutcome.ParsedRow;
import com.azzaghanmi.dataimporthub.domain.ParseOutcome.RejectedRow;
import org.springframework.stereotype.Component;

/**
 * Reads a CSV file: the first line is the header, every other line is a data row.
 * Values may be wrapped in double quotes, e.g. {@code 1,"Tunis, Tunisia"}.
 *
 * <p>SOLID – <b>SRP</b>: this class only knows how to read CSV.</p>
 */
@Component
public class CsvFileParser implements FileParser {

    private static final System.Logger LOG = System.getLogger(CsvFileParser.class.getName());

    @Override
    public FileFormat supportedFormat() {
        return FileFormat.CSV;
    }

    @Override
    public List<ParseOutcome> parse(ImportSource source) {
        // Java 21 – record pattern with instanceof: check the type AND extract the fields
        if (!(source instanceof CsvSource(String fileName, String content, char delimiter))) {
            throw new IllegalArgumentException("CsvFileParser can only read CSV sources");
        }
        LOG.log(System.Logger.Level.INFO, () -> ImportContext.label() + " parsing CSV file " + fileName);

        List<String> lines = content.lines().toList();
        int headerIndex = firstNonBlankLine(lines);
        if (headerIndex < 0) {
            return List.of();
        }

        List<String> headers = splitLine(lines.get(headerIndex), delimiter).stream()
                .map(String::strip)
                .toList();
        String headerProblem = checkHeader(headers);
        if (headerProblem != null) {
            return List.of(new RejectedRow(headerIndex + 1, headerProblem));
        }

        List<ParseOutcome> outcomes = new ArrayList<>();
        for (int i = headerIndex + 1; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line.isBlank()) {
                continue;
            }
            int rowNumber = i + 1; // human line number (header = line 1)
            List<String> values = splitLine(line, delimiter);
            if (values.size() != headers.size()) {
                outcomes.add(new RejectedRow(rowNumber,
                        "expected " + headers.size() + " columns but found " + values.size()));
            } else if (values.stream().allMatch(String::isBlank)) {
                outcomes.add(new RejectedRow(rowNumber, "all values are empty"));
            } else {
                outcomes.add(new ParsedRow(rowNumber, JsonText.object(headers, values)));
            }
        }
        return outcomes;
    }

    private static int firstNonBlankLine(List<String> lines) {
        for (int i = 0; i < lines.size(); i++) {
            if (!lines.get(i).isBlank()) {
                return i;
            }
        }
        return -1;
    }

    private static String checkHeader(List<String> headers) {
        if (headers.stream().anyMatch(String::isBlank)) {
            return "the header contains an empty column name";
        }
        Set<String> unique = new HashSet<>(headers);
        if (unique.size() != headers.size()) {
            return "the header contains duplicate column names";
        }
        return null;
    }

    /** Splits one CSV line, respecting values wrapped in double quotes ("" = escaped quote). */
    static List<String> splitLine(String line, char delimiter) {
        List<String> values = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    current.append('"');
                    i++;
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (c == delimiter && !inQuotes) {
                values.add(current.toString().strip());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        values.add(current.toString().strip());
        return values;
    }
}

package com.azzaghanmi.dataimporthub.parser;

import com.azzaghanmi.dataimporthub.domain.CsvSource;
import com.azzaghanmi.dataimporthub.domain.FileFormat;
import com.azzaghanmi.dataimporthub.domain.JsonSource;
import com.azzaghanmi.dataimporthub.domain.ParseOutcome;
import com.azzaghanmi.dataimporthub.domain.ParseOutcome.ParsedRow;
import com.azzaghanmi.dataimporthub.domain.ParseOutcome.RejectedRow;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CsvFileParserTest {

    private CsvFileParser parser;

    @BeforeEach
    void setUp() {
        parser = new CsvFileParser();
    }

    @Test
    void supportedFormat_shouldBeCsv() {
        assertThat(parser.supportedFormat()).isEqualTo(FileFormat.CSV);
    }

    @Test
    void parse_shouldConvertEachLineToJson() {
        CsvSource source = new CsvSource("customers.csv", "id,name\n1,Alice\n2,Bob\n", ',');

        List<ParseOutcome> outcomes = parser.parse(source);

        assertThat(outcomes).containsExactly(
                new ParsedRow(2, "{\"id\":\"1\",\"name\":\"Alice\"}"),
                new ParsedRow(3, "{\"id\":\"2\",\"name\":\"Bob\"}"));
    }

    @Test
    void parse_shouldKeepDelimiterInsideQuotes() {
        CsvSource source = new CsvSource("cities.csv", "id,city\n1,\"Tunis, Tunisia\"", ',');

        assertThat(parser.parse(source))
                .containsExactly(new ParsedRow(2, "{\"id\":\"1\",\"city\":\"Tunis, Tunisia\"}"));
    }

    @Test
    void parse_shouldReadSemicolonFiles() {
        CsvSource source = new CsvSource("sales.csv", "id;amount\n1;10,5", ';');

        assertThat(parser.parse(source))
                .containsExactly(new ParsedRow(2, "{\"id\":\"1\",\"amount\":\"10,5\"}"));
    }

    @Test
    void parse_shouldRejectRowsWithWrongColumnCount() {
        CsvSource source = new CsvSource("bad.csv", "id,name\n1,Alice\n2\n\n3,Carl", ',');

        List<ParseOutcome> outcomes = parser.parse(source);

        assertThat(outcomes).hasSize(3);
        assertThat(outcomes.get(1)).isEqualTo(new RejectedRow(3, "expected 2 columns but found 1"));
        assertThat(outcomes).filteredOn(o -> o instanceof ParsedRow).hasSize(2);
    }

    @Test
    void parse_shouldRejectDuplicateHeaders() {
        CsvSource source = new CsvSource("dup.csv", "id,id\n1,2", ',');

        assertThat(parser.parse(source))
                .containsExactly(new RejectedRow(1, "the header contains duplicate column names"));
    }

    @Test
    void parse_shouldReturnNothing_forHeaderOnly() {
        assertThat(parser.parse(new CsvSource("empty.csv", "id,name\n", ','))).isEmpty();
    }

    @Test
    void parse_shouldRefuseJsonSource() {
        assertThatThrownBy(() -> parser.parse(new JsonSource("a.json", "[]")))
                .isInstanceOf(IllegalArgumentException.class);
    }
}

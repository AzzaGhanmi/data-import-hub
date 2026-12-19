package com.azzaghanmi.dataimporthub.parser;

import com.azzaghanmi.dataimporthub.domain.CsvSource;
import com.azzaghanmi.dataimporthub.domain.JsonSource;
import com.azzaghanmi.dataimporthub.exception.UnsupportedFileException;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ParserRegistryTest {

    @Test
    void parserFor_shouldReturnTheMatchingParser() {
        ParserRegistry registry = new ParserRegistry(List.of(new CsvFileParser(), new JsonFileParser()));

        assertThat(registry.parserFor(new CsvSource("a.csv", "", ','))).isInstanceOf(CsvFileParser.class);
        assertThat(registry.parserFor(new JsonSource("a.json", ""))).isInstanceOf(JsonFileParser.class);
    }

    @Test
    void parserFor_shouldFail_whenNoParserIsRegistered() {
        ParserRegistry registry = new ParserRegistry(List.of(new CsvFileParser()));

        assertThatThrownBy(() -> registry.parserFor(new JsonSource("a.json", "[]")))
                .isInstanceOf(UnsupportedFileException.class)
                .hasMessageContaining("no parser registered for JSON");
    }

    @Test
    void constructor_shouldRefuseTwoParsersForTheSameFormat() {
        assertThatThrownBy(() -> new ParserRegistry(List.of(new CsvFileParser(), new CsvFileParser())))
                .isInstanceOf(IllegalStateException.class);
    }
}

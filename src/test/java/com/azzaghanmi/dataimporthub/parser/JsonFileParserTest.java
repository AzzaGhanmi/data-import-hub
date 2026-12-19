package com.azzaghanmi.dataimporthub.parser;

import com.azzaghanmi.dataimporthub.domain.CsvSource;
import com.azzaghanmi.dataimporthub.domain.JsonSource;
import com.azzaghanmi.dataimporthub.domain.ParseOutcome;
import com.azzaghanmi.dataimporthub.domain.ParseOutcome.ParsedRow;
import com.azzaghanmi.dataimporthub.domain.ParseOutcome.RejectedRow;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JsonFileParserTest {

    private final JsonFileParser parser = new JsonFileParser();

    @Test
    void parse_shouldAcceptEveryObjectOfTheArray() {
        JsonSource source = new JsonSource("products.json",
                "[{\"id\":1,\"name\":\"Laptop\"},{\"id\":2,\"name\":\"Phone\"}]");

        List<ParseOutcome> outcomes = parser.parse(source);

        assertThat(outcomes).hasSize(2).allMatch(o -> o instanceof ParsedRow);
        assertThat(((ParsedRow) outcomes.getFirst()).json()).contains("\"name\":\"Laptop\"");
    }

    @Test
    void parse_shouldRejectElementsThatAreNotObjects() {
        JsonSource source = new JsonSource("mixed.json", "[{\"id\":1}, 42, {}]");

        List<ParseOutcome> outcomes = parser.parse(source);

        assertThat(outcomes).hasSize(3);
        assertThat(outcomes.get(1)).isEqualTo(new RejectedRow(2, "element is not a non-empty JSON object"));
        assertThat(outcomes.get(2)).isInstanceOf(RejectedRow.class);
    }

    @Test
    void parse_shouldRejectInvalidJson() {
        List<ParseOutcome> outcomes = parser.parse(new JsonSource("broken.json", "[{\"id\": 1,"));

        assertThat(outcomes).hasSize(1);
        assertThat(((RejectedRow) outcomes.getFirst()).reason()).startsWith("invalid JSON");
    }

    @Test
    void parse_shouldRejectRootObject() {
        assertThat(parser.parse(new JsonSource("object.json", "{\"id\":1}")))
                .containsExactly(new RejectedRow(1, "the file must contain an array of objects"));
    }

    @Test
    void parse_shouldRefuseCsvSource() {
        assertThatThrownBy(() -> parser.parse(new CsvSource("a.csv", "id", ',')))
                .isInstanceOf(IllegalArgumentException.class);
    }
}

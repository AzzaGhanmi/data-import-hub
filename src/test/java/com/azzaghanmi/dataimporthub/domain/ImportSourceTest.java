package com.azzaghanmi.dataimporthub.domain;

import com.azzaghanmi.dataimporthub.exception.UnsupportedFileException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Unit tests (JUnit 5 + AssertJ) for the sealed ImportSource hierarchy.
 */
class ImportSourceTest {

    @Test
    void of_shouldCreateCsvSource_withCommaDelimiter() {
        ImportSource source = ImportSource.of("customers.csv", "id,name\n1,Alice");

        assertThat(source).isInstanceOf(CsvSource.class);
        assertThat(source.format()).isEqualTo(FileFormat.CSV);
        assertThat(((CsvSource) source).delimiter()).isEqualTo(',');
    }

    @Test
    void of_shouldDetectSemicolonDelimiter() {
        ImportSource source = ImportSource.of("SALES.CSV", "id;amount\n1;10,5");

        // Java 21 record pattern used in a test
        if (source instanceof CsvSource(String fileName, String content, char delimiter)) {
            assertThat(fileName).isEqualTo("SALES.CSV");
            assertThat(delimiter).isEqualTo(';');
        } else {
            throw new AssertionError("Expected a CsvSource");
        }
    }

    @Test
    void of_shouldCreateJsonSource() {
        ImportSource source = ImportSource.of("products.json", "[]");

        assertThat(source).isEqualTo(new JsonSource("products.json", "[]"));
        assertThat(source.format()).isEqualTo(FileFormat.JSON);
    }

    @Test
    void of_shouldRejectUnsupportedExtension() {
        assertThatThrownBy(() -> ImportSource.of("report.pdf", "..."))
                .isInstanceOf(UnsupportedFileException.class)
                .hasMessageContaining("report.pdf")
                .hasMessageContaining("only .csv and .json");
    }

    @Test
    void of_shouldRejectMissingFileName() {
        assertThatThrownBy(() -> ImportSource.of("  ", "a,b"))
                .isInstanceOf(UnsupportedFileException.class)
                .hasMessageContaining("(unnamed file)");
    }

    @Test
    void csvSource_shouldRejectUnknownDelimiter() {
        assertThatThrownBy(() -> new CsvSource("a.csv", "x", '|'))
                .isInstanceOf(IllegalArgumentException.class);
    }
}

package com.azzaghanmi.dataimporthub.domain;

import com.azzaghanmi.dataimporthub.domain.ImportResult.Failure;
import com.azzaghanmi.dataimporthub.domain.ImportResult.PartialSuccess;
import com.azzaghanmi.dataimporthub.domain.ImportResult.Success;
import com.azzaghanmi.dataimporthub.domain.ParseOutcome.ParsedRow;
import com.azzaghanmi.dataimporthub.domain.ParseOutcome.RejectedRow;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ImportResultTest {

    @Test
    void from_shouldReturnSuccess_whenEveryRowIsValid() {
        ImportResult result = ImportResult.from(List.of(new ParsedRow(2, "{}"), new ParsedRow(3, "{}")));

        assertThat(result).isEqualTo(new Success(2));
    }

    @Test
    void from_shouldReturnPartialSuccess_withFirstError() {
        ImportResult result = ImportResult.from(List.of(
                new ParsedRow(2, "{}"),
                new RejectedRow(3, "bad value"),
                new RejectedRow(4, "other problem")));

        assertThat(result).isEqualTo(new PartialSuccess(3, 1, 2, "Row 3: bad value"));
    }

    @Test
    void from_shouldReturnFailure_whenAllRowsAreRejected() {
        ImportResult result = ImportResult.from(List.of(new RejectedRow(2, "bad value")));

        assertThat(result).isInstanceOf(Failure.class);
        assertThat(((Failure) result).reason()).contains("All rows were rejected").contains("Row 2");
    }

    @Test
    void from_shouldReturnFailure_whenThereIsNoRow() {
        assertThat(ImportResult.from(List.of())).isEqualTo(new Failure("The file contains no data rows"));
    }
}

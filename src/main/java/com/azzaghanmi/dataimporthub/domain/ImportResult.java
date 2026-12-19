package com.azzaghanmi.dataimporthub.domain;

import com.azzaghanmi.dataimporthub.domain.ParseOutcome.ParsedRow;
import com.azzaghanmi.dataimporthub.domain.ParseOutcome.RejectedRow;

import java.util.List;

/**
 * Final result of an import job: exactly one of three possible cases.
 */
public sealed interface ImportResult
        permits ImportResult.Success, ImportResult.PartialSuccess, ImportResult.Failure {

    /** Every row was valid. */
    record Success(int totalRows) implements ImportResult { }

    /** Some rows were valid, some were rejected. */
    record PartialSuccess(int totalRows, int validRows, int rejectedRows, String firstError)
            implements ImportResult { }

    /** Nothing could be imported. */
    record Failure(String reason) implements ImportResult { }

    /**
     * Summarises the parsing outcomes.
     * Java 21 – <b>record patterns</b> extract the fields of each outcome directly.
     */
    static ImportResult from(List<ParseOutcome> outcomes) {
        if (outcomes == null || outcomes.isEmpty()) {
            return new Failure("The file contains no data rows");
        }

        int valid = 0;
        int rejected = 0;
        String firstError = null;

        for (ParseOutcome outcome : outcomes) {
            switch (outcome) {
                case ParsedRow(_, _) -> valid++;
                case RejectedRow(int row, String reason) -> {
                    rejected++;
                    if (firstError == null) {
                        firstError = "Row " + row + ": " + reason;
                    }
                }
            }
        }

        if (valid == 0) {
            return new Failure("All rows were rejected. " + firstError);
        }
        if (rejected == 0) {
            return new Success(valid);
        }
        return new PartialSuccess(valid + rejected, valid, rejected, firstError);
    }
}

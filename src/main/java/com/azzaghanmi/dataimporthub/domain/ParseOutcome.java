package com.azzaghanmi.dataimporthub.domain;

/**
 * Result of parsing ONE line (CSV) or ONE element (JSON).
 * A row is either accepted ({@link ParsedRow}) or rejected ({@link RejectedRow}).
 */
public sealed interface ParseOutcome permits ParseOutcome.ParsedRow, ParseOutcome.RejectedRow {

    int rowNumber();

    /** A valid row, converted to a JSON object string. */
    record ParsedRow(int rowNumber, String json) implements ParseOutcome { }

    /** An invalid row and the reason why it was rejected. */
    record RejectedRow(int rowNumber, String reason) implements ParseOutcome { }
}

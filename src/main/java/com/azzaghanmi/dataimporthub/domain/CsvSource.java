package com.azzaghanmi.dataimporthub.domain;

import java.util.Objects;

/**
 * A CSV file. Java 21 – <b>record</b>: immutable data with generated
 * constructor, accessors, equals(), hashCode() and toString().
 */
public record CsvSource(String fileName, String content, char delimiter) implements ImportSource {

    /** Compact constructor: validates the components before they are stored. */
    public CsvSource {
        Objects.requireNonNull(fileName, "fileName must not be null");
        Objects.requireNonNull(content, "content must not be null");
        if (delimiter != ',' && delimiter != ';') {
            throw new IllegalArgumentException("Unsupported CSV delimiter: " + delimiter);
        }
    }
}

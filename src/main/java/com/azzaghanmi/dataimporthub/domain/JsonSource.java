package com.azzaghanmi.dataimporthub.domain;

import java.util.Objects;

/**
 * A JSON file. Expected content: an array of objects, e.g. {@code [{"id":1}, {"id":2}]}.
 */
public record JsonSource(String fileName, String content) implements ImportSource {

    public JsonSource {
        Objects.requireNonNull(fileName, "fileName must not be null");
        Objects.requireNonNull(content, "content must not be null");
    }
}

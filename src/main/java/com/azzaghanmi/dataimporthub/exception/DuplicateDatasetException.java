package com.azzaghanmi.dataimporthub.exception;

/**
 * Thrown when a dataset with the same name already exists.
 */
public class DuplicateDatasetException extends RuntimeException {

    public DuplicateDatasetException(String name) {
        super("A dataset named '" + name + "' already exists");
    }
}

package com.azzaghanmi.dataimporthub.exception;

/**
 * Thrown when a dataset or an import job does not exist.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String resource, Long id) {
        // Java 25 – Flexible Constructor Bodies: validate the arguments before super()
        if (resource == null || resource.isBlank()) {
            throw new IllegalArgumentException("resource must not be blank");
        }
        super(resource + " with id " + id + " was not found");
    }
}

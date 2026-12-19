package com.azzaghanmi.dataimporthub.exception;

/**
 * Thrown when an uploaded file cannot be imported (wrong extension, no name...).
 */
public class UnsupportedFileException extends RuntimeException {

    private final String fileName;

    public UnsupportedFileException(String fileName, String reason) {
        // Java 25 – Flexible Constructor Bodies (JEP 513):
        // we can prepare the values BEFORE calling super().
        String safeName = (fileName == null || fileName.isBlank()) ? "(unnamed file)" : fileName.strip();
        super("Unsupported file '" + safeName + "': " + reason);
        this.fileName = safeName;
    }

    public String getFileName() {
        return fileName;
    }
}

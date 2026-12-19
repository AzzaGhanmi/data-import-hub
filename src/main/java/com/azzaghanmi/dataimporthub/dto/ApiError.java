package com.azzaghanmi.dataimporthub.dto;

import java.time.LocalDateTime;

/**
 * Error body returned by the REST API.
 */
public record ApiError(int status, String error, String message, LocalDateTime timestamp) {

    public static ApiError of(int status, String error, String message) {
        return new ApiError(status, error, message, LocalDateTime.now());
    }
}

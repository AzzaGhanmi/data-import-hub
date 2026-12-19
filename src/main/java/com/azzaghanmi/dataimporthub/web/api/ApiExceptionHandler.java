package com.azzaghanmi.dataimporthub.web.api;

import com.azzaghanmi.dataimporthub.dto.ApiError;
import com.azzaghanmi.dataimporthub.exception.ResourceNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Error handling for the REST API only: returns JSON instead of an HTML page.
 */
@RestControllerAdvice(basePackageClasses = ApiExceptionHandler.class)
public class ApiExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ApiError notFound(ResourceNotFoundException e) {
        return ApiError.of(HttpStatus.NOT_FOUND.value(), "Not Found", e.getMessage());
    }
}

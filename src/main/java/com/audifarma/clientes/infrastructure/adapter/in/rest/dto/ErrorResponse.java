package com.audifarma.clientes.infrastructure.adapter.in.rest.dto;

import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO estándar de respuesta de error.
 */
public record ErrorResponse(
        LocalDateTime timestamp,
        int status,
        String error,
        String message,
        List<String> validationErrors
) {
    public static ErrorResponse of(int status, String error, String message) {
        return new ErrorResponse(LocalDateTime.now(), status, error, message, null);
    }

    public static ErrorResponse ofValidation(int status, String error, String message,
                                              List<String> validationErrors) {
        return new ErrorResponse(LocalDateTime.now(), status, error, message, validationErrors);
    }
}

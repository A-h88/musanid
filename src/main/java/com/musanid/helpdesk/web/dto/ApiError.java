package com.musanid.helpdesk.web.dto;

import java.time.LocalDateTime;
import java.util.Map;

/** Uniform JSON error body returned by the REST API. */
public record ApiError(LocalDateTime timestamp, int status, String error, String message,
                       Map<String, String> fieldErrors) {

    public static ApiError of(int status, String error, String message) {
        return new ApiError(LocalDateTime.now(), status, error, message, Map.of());
    }
}

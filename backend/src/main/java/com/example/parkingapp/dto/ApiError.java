package com.example.parkingapp.dto;

import java.time.OffsetDateTime;
import java.util.Map;

/**
 * Unified error payload for REST API.
 */
public record ApiError(
    OffsetDateTime timestamp,
    int status,
    String error,
    String message,
    String path,
    Map<String, String> validationErrors
) {}

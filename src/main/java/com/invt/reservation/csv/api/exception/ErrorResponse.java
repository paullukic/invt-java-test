package com.invt.reservation.csv.api.exception;

/**
 * Structured error response for API clients.
 * Provides a machine-readable error code and a human-readable message.
 */
public record ErrorResponse(String code, String message) {}

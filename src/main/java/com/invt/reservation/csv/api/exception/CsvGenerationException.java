package com.invt.reservation.csv.api.exception;

// Extending RuntimeException is often preferred in Spring/microservices to avoid 
// cluttering method signatures with checked exceptions, but we'll make it explicit
// and use the standard pattern for controlled handling.

public class CsvGenerationException extends RuntimeException {

    // Include context variables if needed, e.g., assetId, marketId

    public CsvGenerationException(String message, Throwable cause) {
        super(message, cause);
    }
}
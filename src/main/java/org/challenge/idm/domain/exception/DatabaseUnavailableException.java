package org.challenge.idm.domain.exception;

/**
 * Exception thrown when the database is unavailable (Circuit Breaker open).
 */
public class DatabaseUnavailableException extends RuntimeException {

    public DatabaseUnavailableException(String message) {
        super("Database service unavailable: " + message);
    }
}


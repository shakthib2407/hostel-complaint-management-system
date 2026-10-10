package com.hostel.complaint.util;

/**
 * Custom application exception for database connectivity and query failures.
 * Demonstrates OOP Exception Handling and fault encapsulation.
 */
public class DatabaseException extends RuntimeException {

    public DatabaseException(String message) {
        super(message);
    }

    public DatabaseException(String message, Throwable cause) {
        super(message, cause);
    }
}

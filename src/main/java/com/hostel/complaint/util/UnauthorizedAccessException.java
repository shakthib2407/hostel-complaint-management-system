package com.hostel.complaint.util;

/**
 * Custom application exception thrown when a student attempts to view or modify
 * records belonging to another resident.
 */
public class UnauthorizedAccessException extends RuntimeException {

    public UnauthorizedAccessException(String message) {
        super(message);
    }
}

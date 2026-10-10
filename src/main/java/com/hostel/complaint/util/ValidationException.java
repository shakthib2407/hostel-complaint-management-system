package com.hostel.complaint.util;

/**
 * Custom application exception for input validation failures.
 */
public class ValidationException extends Exception {

    public ValidationException(String message) {
        super(message);
    }
}

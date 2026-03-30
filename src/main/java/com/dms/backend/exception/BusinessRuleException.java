package com.dms.backend.exception;

/**
 * Thrown when a business rule is violated.
 *
 * <p>Results in HTTP 422. Full exception hierarchy defined in Task 20.
 */
public class BusinessRuleException extends RuntimeException {

    public BusinessRuleException(String message) {
        super(message);
    }
}

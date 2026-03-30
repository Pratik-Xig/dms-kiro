package com.dms.backend.exception;

/**
 * Thrown when a create operation would violate a unique constraint.
 *
 * <p>Results in HTTP 409 Conflict.
 * Examples: duplicate email on user creation, duplicate code on dealer creation.
 */
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }
}

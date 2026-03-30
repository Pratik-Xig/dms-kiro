package com.dms.backend.exception;

/**
 * Thrown when a requested resource does not exist or has been soft-deleted.
 *
 * <p>Results in HTTP 404. Full exception hierarchy defined in Task 20.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }

    public ResourceNotFoundException(String entityName, Object id) {
        super(entityName + " with id " + id + " not found");
    }
}

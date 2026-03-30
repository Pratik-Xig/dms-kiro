package com.dms.backend.exception;

/**
 * Thrown when an authenticated user attempts an action they are not permitted to perform.
 *
 * <p>Results in HTTP 403 Forbidden.
 * Thrown by service-layer authorization checks (both Step 1 coarse role check
 * and Step 2 fine-grained scope check in the two-step authorization pattern).
 */
public class ForbiddenException extends RuntimeException {

    public ForbiddenException(String message) {
        super(message);
    }
}

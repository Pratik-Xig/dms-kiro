package com.dms.backend.service;

import com.dms.backend.enums.AuditAction;

/**
 * Service for writing audit log entries.
 *
 * <p>All mandatory audit writes use {@code @Transactional(propagation = REQUIRES_NEW)}
 * so they commit independently of the calling transaction. This ensures audit entries
 * are persisted even when the main business transaction rolls back.
 *
 * <p>Full implementation in Task 21 ({@code AuditLogServiceImpl}).
 * This interface is defined here so auth and domain services can depend on it
 * without a circular dependency.
 */
public interface AuditLogService {

    /**
     * Writes an audit log entry.
     *
     * @param userId     the actor's user ID (nullable for pre-authentication events)
     * @param action     the audited action
     * @param entityType the type of entity affected (e.g., "USER", "DEALER")
     * @param entityId   the ID of the affected entity (nullable)
     * @param oldValue   the previous value as JSON or plain text (nullable)
     * @param newValue   the new value as JSON or plain text (nullable)
     * @param ipAddress  the client IP address (nullable)
     */
    void log(Long userId,
             AuditAction action,
             String entityType,
             Long entityId,
             String oldValue,
             String newValue,
             String ipAddress);
}

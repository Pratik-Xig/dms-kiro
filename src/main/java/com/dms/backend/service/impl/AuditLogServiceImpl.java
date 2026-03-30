package com.dms.backend.service.impl;

import com.dms.backend.entity.AuditLog;
import com.dms.backend.enums.AuditAction;
import com.dms.backend.repository.AuditLogRepository;
import com.dms.backend.service.AuditLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementation of {@link AuditLogService}.
 *
 * <p>Every call to {@link #log} runs in a {@code REQUIRES_NEW} transaction,
 * which means the audit write always commits independently of the calling
 * transaction. If the main business transaction rolls back, the audit entry
 * is still persisted.
 *
 * <p>This is critical for mandatory audit actions such as login failures,
 * status changes, and permission modifications — these must be recorded
 * even when the triggering operation fails.
 *
 * <p>The {@link AuditLog} entity is append-only. No update or delete
 * operations are performed here or anywhere in the application.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuditLogServiceImpl implements AuditLogService {

    private final AuditLogRepository auditLogRepository;

    /**
     * {@inheritDoc}
     *
     * <p>Runs in {@code REQUIRES_NEW} — always commits independently.
     * Failures in audit writing are logged at ERROR level but do not
     * propagate to the caller to avoid masking the original business error.
     */
    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void log(Long userId,
                    AuditAction action,
                    String entityType,
                    Long entityId,
                    String oldValue,
                    String newValue,
                    String ipAddress) {
        try {
            AuditLog entry = new AuditLog();
            entry.setUserId(userId);
            entry.setAction(action.name());
            entry.setEntityType(entityType);
            entry.setEntityId(entityId);
            entry.setOldValue(oldValue);
            entry.setNewValue(newValue);
            entry.setIpAddress(ipAddress);

            auditLogRepository.save(entry);

        } catch (Exception e) {
            // Audit write failure must not mask the original business error.
            // Log at ERROR level for server-side diagnostics.
            log.error("Failed to write audit log entry: action={}, entityType={}, entityId={}, error={}",
                    action, entityType, entityId, e.getMessage(), e);
        }
    }
}

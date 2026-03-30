package com.dms.backend.repository;

import com.dms.backend.entity.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository for {@link AuditLog} entities.
 *
 * <p>Append-only — no delete or update methods are exposed.
 * Only {@code save} (insert) and read operations are permitted.
 */
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
    // Read methods added as needed for Admin audit log search (future module).
    // No delete methods — audit records are never removed.
}

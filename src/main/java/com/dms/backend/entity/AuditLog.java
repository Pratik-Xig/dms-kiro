package com.dms.backend.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Persistent audit log record.
 *
 * <p>Append-only — no update or delete operations are permitted on this table
 * through the application. Records are written in a {@code REQUIRES_NEW}
 * transaction so they persist even when the main business transaction rolls back.
 *
 * <p>Hard delete is prohibited. Records are retained indefinitely for compliance
 * and audit trail purposes.
 */
@Entity
@Table(name = "audit_log")
@Getter
@Setter
@NoArgsConstructor
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The user who performed the action.
     * Nullable for pre-authentication events (e.g., failed login before user is resolved).
     * Not a FK — audit records must survive user soft-deletion.
     */
    @Column(name = "user_id")
    private Long userId;

    /** The audited action. Stored as the enum name string. */
    @Column(nullable = false, length = 100)
    private String action;

    /** The type of entity affected (e.g., "USER", "DEALER", "BOOKING"). */
    @Column(name = "entity_type", length = 100)
    private String entityType;

    /** The ID of the affected entity. Nullable for system-level events. */
    @Column(name = "entity_id")
    private Long entityId;

    /** Previous value as JSON or plain text. Nullable. */
    @Column(name = "old_value", columnDefinition = "TEXT")
    private String oldValue;

    /** New value as JSON or plain text. Nullable. */
    @Column(name = "new_value", columnDefinition = "TEXT")
    private String newValue;

    /** Client IP address. Nullable. */
    @Column(name = "ip_address", length = 100)
    private String ipAddress;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}

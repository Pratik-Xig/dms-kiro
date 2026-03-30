package com.dms.backend.entity;

import com.dms.backend.enums.UserStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Represents an authenticated user in the DMS.
 *
 * <p>Full field list and constraints are defined in Design §8.2.
 * A {@code User} record backs every human actor in the system regardless of role.
 * Role-specific operational data (e.g., employee designation) lives in separate
 * entities linked to this one.
 *
 * <p>Soft delete: {@code deletedAt} is set instead of removing the row.
 * Hard delete is prohibited.
 *
 * <p>The {@code passwordHash} field is never returned in API responses.
 * It is set only via BCrypt encoding in {@code UserServiceImpl}.
 */
@Entity
@Table(
    name = "users",
    uniqueConstraints = @UniqueConstraint(name = "uq_users_email", columnNames = "email")
)
@Getter
@Setter
@NoArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, unique = true, length = 255)
    private String email;

    /** BCrypt-hashed password. Never stored as plain text. Never returned in responses. */
    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "role_id", nullable = false)
    private Role role;

    /**
     * The dealership this user belongs to.
     * Null for ADMIN users who have system-wide scope.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "dealer_id")
    private Dealer dealer;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private UserStatus status = UserStatus.ACTIVE;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /** Soft delete timestamp. Null means the record is active. */
    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}

package com.dms.backend.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Persisted refresh token record.
 *
 * <p>The raw refresh token (UUID) is NEVER stored. Only its SHA-256 hash
 * is persisted in {@code token_hash}. The raw token is returned to the client
 * once via HttpOnly cookie and never stored server-side.
 *
 * <p>Hard delete is prohibited — records are retained and marked
 * {@code revoked = true} or allowed to expire naturally.
 *
 * <p>Rotation strategy: on every successful refresh, the existing record is
 * marked {@code revoked = true} and a new record is created. Each token is
 * single-use.
 *
 * <p>Bulk revocation: {@code user_id} is indexed to support efficient
 * {@code UPDATE ... WHERE user_id = ? AND revoked = false} queries used
 * when a user is deactivated, blocked, or resets their password.
 */
@Entity
@Table(
    name = "refresh_tokens",
    indexes = {
        @Index(name = "idx_refresh_tokens_user_id", columnList = "user_id"),
        @Index(name = "idx_refresh_tokens_token_hash", columnList = "token_hash")
    }
)
@Getter
@Setter
@NoArgsConstructor
public class RefreshToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * FK to the owning user.
     * Indexed for efficient bulk revocation queries by user.
     */
    @Column(name = "user_id", nullable = false)
    private Long userId;

    /**
     * SHA-256 hash of the raw refresh token UUID.
     * Unique and indexed for fast lookup during token validation.
     */
    @Column(name = "token_hash", nullable = false, unique = true, length = 64)
    private String tokenHash;

    /** Token expiry timestamp. */
    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;

    /**
     * Whether this token has been revoked.
     * Set to {@code true} on logout, rotation, user deactivation,
     * dealer deactivation, or password reset.
     */
    @Column(nullable = false)
    private boolean revoked = false;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}

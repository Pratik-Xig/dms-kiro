package com.dms.backend.enums;

/**
 * Lifecycle status of a {@code User} account.
 *
 * <ul>
 *   <li>{@code ACTIVE}   — user can log in and perform operations</li>
 *   <li>{@code INACTIVE} — user is disabled; all refresh tokens are revoked on transition</li>
 *   <li>{@code BLOCKED}  — user is blocked; all refresh tokens are revoked on transition</li>
 * </ul>
 */
public enum UserStatus {
    ACTIVE,
    INACTIVE,
    BLOCKED
}

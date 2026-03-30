package com.dms.backend.enums;

/**
 * Lifecycle status of a {@code Dealer}.
 *
 * <ul>
 *   <li>{@code ACTIVE}    — dealer is operational; users can log in</li>
 *   <li>{@code INACTIVE}  — dealer is disabled; all user refresh tokens are revoked on transition</li>
 *   <li>{@code SUSPENDED} — dealer is suspended; all user refresh tokens are revoked on transition</li>
 * </ul>
 */
public enum DealerStatus {
    ACTIVE,
    INACTIVE,
    SUSPENDED
}

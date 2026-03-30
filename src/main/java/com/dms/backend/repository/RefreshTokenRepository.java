package com.dms.backend.repository;

import com.dms.backend.entity.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository for {@link RefreshToken} entities.
 *
 * <p>Hard delete is prohibited — no delete methods are exposed.
 * Records are only marked {@code revoked = true} or allowed to expire.
 *
 * <p>Bulk revocation methods use {@code @Modifying @Query} for efficient
 * single-statement updates rather than load-then-save patterns.
 */
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    /**
     * Find a token by its SHA-256 hash.
     * Used during token validation and rotation.
     */
    Optional<RefreshToken> findByTokenHash(String tokenHash);

    /**
     * Find all active (non-revoked, non-expired) tokens for a user.
     * Used to verify a user has active sessions before bulk revocation.
     */
    List<RefreshToken> findAllByUserIdAndRevokedFalseAndExpiresAtAfter(
            Long userId, LocalDateTime now);

    /**
     * Bulk-revoke all active tokens for a specific user.
     *
     * <p>Called when:
     * <ul>
     *   <li>User status is changed to INACTIVE or BLOCKED</li>
     *   <li>User password is reset</li>
     *   <li>User explicitly logs out (revokes all sessions)</li>
     * </ul>
     *
     * <p>Uses a single UPDATE statement for efficiency.
     * Runs in the same transaction as the triggering operation.
     */
    @Modifying
    @Query("UPDATE RefreshToken rt SET rt.revoked = true " +
           "WHERE rt.userId = :userId AND rt.revoked = false")
    void revokeAllByUserId(@Param("userId") Long userId);

    /**
     * Bulk-revoke all active tokens for all users belonging to a dealer.
     *
     * <p>Called when dealer status is changed to INACTIVE or SUSPENDED.
     * Joins to the users table to find all users of the dealer.
     *
     * <p>Uses a single UPDATE statement for efficiency.
     * Runs in the same transaction as the triggering operation.
     */
    @Modifying
    @Query("UPDATE RefreshToken rt SET rt.revoked = true " +
           "WHERE rt.revoked = false " +
           "AND rt.userId IN (SELECT u.id FROM User u WHERE u.dealer.id = :dealerId)")
    void revokeAllByDealerId(@Param("dealerId") Long dealerId);
}

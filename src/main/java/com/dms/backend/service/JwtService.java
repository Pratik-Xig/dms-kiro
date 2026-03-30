package com.dms.backend.service;

import com.dms.backend.config.AppProperties;
import com.dms.backend.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * Stateless service responsible for all JWT operations.
 *
 * <p>Has no knowledge of HTTP, Spring Security context, or business rules.
 * It only creates, validates, and parses JWT tokens.
 *
 * <p>Claims embedded in every access token:
 * <ul>
 *   <li>{@code sub}      — user ID (String)</li>
 *   <li>{@code email}    — user email</li>
 *   <li>{@code role}     — role name (e.g., "ADMIN", "DEALER", "EMPLOYEE")</li>
 *   <li>{@code dealerId} — dealer ID as String, or null for ADMIN users</li>
 *   <li>{@code iat}      — issued-at timestamp</li>
 *   <li>{@code exp}      — expiry timestamp</li>
 * </ul>
 *
 * <p>The signing key is derived from {@code JWT_SECRET} via HMAC-SHA256.
 * The secret must be at least 32 characters (256 bits).
 */
@Slf4j
@Service
public class JwtService {

    private static final String CLAIM_EMAIL    = "email";
    private static final String CLAIM_ROLE     = "role";
    private static final String CLAIM_DEALER_ID = "dealerId";

    private final SecretKey signingKey;
    private final long expiryMs;

    public JwtService(AppProperties appProperties) {
        String secret = appProperties.getJwt().getSecret();
        this.signingKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expiryMs = appProperties.getJwt().getExpiryMs();
    }

    // -------------------------------------------------------------------------
    // Token generation
    // -------------------------------------------------------------------------

    /**
     * Generates a signed JWT access token for the given user.
     *
     * @param user the authenticated user
     * @return signed JWT string
     */
    public String generateAccessToken(User user) {
        long now = System.currentTimeMillis();

        return Jwts.builder()
                .subject(String.valueOf(user.getId()))
                .claim(CLAIM_EMAIL, user.getEmail())
                .claim(CLAIM_ROLE, user.getRole().getName())
                .claim(CLAIM_DEALER_ID,
                        user.getDealer() != null
                                ? String.valueOf(user.getDealer().getId())
                                : null)
                .issuedAt(new Date(now))
                .expiration(new Date(now + expiryMs))
                .signWith(signingKey)
                .compact();
    }

    // -------------------------------------------------------------------------
    // Token validation
    // -------------------------------------------------------------------------

    /**
     * Validates a JWT token's signature and expiry.
     *
     * <p>Never throws — all {@link JwtException} variants are caught internally.
     * Returns {@code false} for any invalid, expired, or malformed token.
     *
     * @param token the raw JWT string
     * @return {@code true} if the token is valid and not expired
     */
    public boolean validateToken(String token) {
        try {
            parseClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            log.debug("JWT validation failed: {}", e.getMessage());
            return false;
        }
    }

    // -------------------------------------------------------------------------
    // Claim extraction
    // -------------------------------------------------------------------------

    /**
     * Extracts the user ID from the {@code sub} claim.
     *
     * @param token a valid JWT string
     * @return user ID as Long
     */
    public Long extractUserId(String token) {
        return Long.parseLong(parseClaims(token).getSubject());
    }

    /**
     * Extracts the email from the {@code email} claim.
     *
     * @param token a valid JWT string
     * @return user email
     */
    public String extractEmail(String token) {
        return parseClaims(token).get(CLAIM_EMAIL, String.class);
    }

    /**
     * Extracts the role name from the {@code role} claim.
     *
     * @param token a valid JWT string
     * @return role name (e.g., "ADMIN")
     */
    public String extractRole(String token) {
        return parseClaims(token).get(CLAIM_ROLE, String.class);
    }

    /**
     * Extracts the dealer ID from the {@code dealerId} claim.
     *
     * @param token a valid JWT string
     * @return dealer ID as Long, or {@code null} for ADMIN users
     */
    public Long extractDealerId(String token) {
        String raw = parseClaims(token).get(CLAIM_DEALER_ID, String.class);
        return raw != null ? Long.parseLong(raw) : null;
    }

    /**
     * Extracts the expiry date from the {@code exp} claim.
     *
     * @param token a valid JWT string
     * @return expiry {@link Date}
     */
    public Date extractExpiry(String token) {
        return parseClaims(token).getExpiration();
    }

    // -------------------------------------------------------------------------
    // Internal helpers
    // -------------------------------------------------------------------------

    private Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}

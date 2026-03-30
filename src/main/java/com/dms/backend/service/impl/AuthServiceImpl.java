package com.dms.backend.service.impl;

import com.dms.backend.config.AppProperties;
import com.dms.backend.dto.LoginRequest;
import com.dms.backend.dto.LoginResponse;
import com.dms.backend.dto.RefreshResult;
import com.dms.backend.dto.UserProfileResponse;
import com.dms.backend.entity.RefreshToken;
import com.dms.backend.entity.User;
import com.dms.backend.enums.AuditAction;
import com.dms.backend.enums.DealerStatus;
import com.dms.backend.enums.UserStatus;
import com.dms.backend.repository.RefreshTokenRepository;
import com.dms.backend.repository.UserRepository;
import com.dms.backend.service.AuditLogService;
import com.dms.backend.service.AuthService;
import com.dms.backend.service.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.UUID;

/**
 * Implementation of {@link AuthService}.
 *
 * <p>Handles login, refresh token rotation, logout, and forced revocation.
 * All mandatory audit writes use {@code REQUIRES_NEW} propagation via
 * {@link AuditLogService} so they persist even if the main transaction rolls back.
 *
 * <p>Security invariants enforced here:
 * <ul>
 *   <li>Raw refresh tokens are never stored — only their SHA-256 hash</li>
 *   <li>Login errors never reveal whether email or password was wrong</li>
 *   <li>Refresh token rotation: old token revoked, new token issued on every refresh</li>
 *   <li>User and dealer status are re-checked on every refresh (not only login)</li>
 *   <li>Bulk revocation is a single UPDATE statement, not load-then-save</li>
 * </ul>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtService jwtService;
    private final AuditLogService auditLogService;
    private final AppProperties appProperties;

    // -------------------------------------------------------------------------
    // Login
    // -------------------------------------------------------------------------

    @Override
    @Transactional
    public LoginResponse login(LoginRequest request, String ipAddress) {
        User user = null;

        try {
            // Authenticate via Spring Security (BCrypt password check)
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getEmail(), request.getPassword()));

            // Load the full user entity after successful authentication
            user = userRepository.findByEmailAndDeletedAtIsNull(request.getEmail())
                    .orElseThrow(() -> new BadCredentialsException("Invalid credentials"));

            // Re-check user status (UserDetailsService already does this, but
            // we check again here to be explicit and to get the full User entity)
            if (user.getStatus() != UserStatus.ACTIVE) {
                auditLogService.log(user.getId(), AuditAction.LOGIN_FAILURE,
                        "USER", user.getId(), null, "Account not active", ipAddress);
                throw new BadCredentialsException("Account is not active");
            }

            // Check dealer status
            if (user.getDealer() != null) {
                DealerStatus dealerStatus = user.getDealer().getStatus();
                if (dealerStatus == DealerStatus.INACTIVE || dealerStatus == DealerStatus.SUSPENDED) {
                    auditLogService.log(user.getId(), AuditAction.LOGIN_FAILURE,
                            "USER", user.getId(), null, "Dealership not active", ipAddress);
                    throw new BadCredentialsException("Dealership is not active");
                }
            }

            // Generate access token
            String accessToken = jwtService.generateAccessToken(user);

            // Generate and persist refresh token (store only the hash)
            String rawToken = UUID.randomUUID().toString();
            String tokenHash = sha256(rawToken);
            long expiryMs = appProperties.getRefreshToken().getExpiryMs();

            RefreshToken refreshToken = new RefreshToken();
            refreshToken.setUserId(user.getId());
            refreshToken.setTokenHash(tokenHash);
            refreshToken.setExpiresAt(LocalDateTime.now().plusSeconds(expiryMs / 1000));
            refreshToken.setRevoked(false);
            refreshTokenRepository.save(refreshToken);

            // Mandatory audit log — REQUIRES_NEW ensures this persists even on rollback
            auditLogService.log(user.getId(), AuditAction.LOGIN_SUCCESS,
                    "USER", user.getId(), null, null, ipAddress);

            UserProfileResponse profile = toProfile(user);
            // Note: rawToken is returned to AuthController which sets it as HttpOnly cookie.
            // It is stored in LoginResponse temporarily for transport — never persisted.
            LoginResponse response = new LoginResponse(accessToken, profile, null);
            response.setRawRefreshToken(rawToken);
            return response;

        } catch (AuthenticationException e) {
            // Generic error — never reveal whether email or password was wrong
            Long actorId = user != null ? user.getId() : null;
            auditLogService.log(actorId, AuditAction.LOGIN_FAILURE,
                    "USER", actorId, null, e.getMessage(), ipAddress);
            // Re-throw as BadCredentialsException with a generic message
            throw new BadCredentialsException("Invalid email or password");
        }
    }

    // -------------------------------------------------------------------------
    // Refresh
    // -------------------------------------------------------------------------

    @Override
    @Transactional
    public RefreshResult refresh(String rawRefreshToken, String ipAddress) {
        String tokenHash = sha256(rawRefreshToken);

        RefreshToken stored = refreshTokenRepository.findByTokenHash(tokenHash)
                .orElseThrow(() -> new BadCredentialsException("Invalid refresh token"));

        // Check not revoked
        if (stored.isRevoked()) {
            throw new BadCredentialsException("Refresh token has been revoked");
        }

        // Check not expired
        if (stored.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new BadCredentialsException("Refresh token has expired");
        }

        // Load user and re-check status (runtime check, not only at login)
        User user = userRepository.findByIdAndDeletedAtIsNull(stored.getUserId())
                .orElseThrow(() -> new BadCredentialsException("User not found"));

        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new BadCredentialsException("Account is not active");
        }

        if (user.getDealer() != null) {
            DealerStatus dealerStatus = user.getDealer().getStatus();
            if (dealerStatus == DealerStatus.INACTIVE || dealerStatus == DealerStatus.SUSPENDED) {
                throw new BadCredentialsException("Dealership is not active");
            }
        }

        // Rotate: revoke old token, create new one
        stored.setRevoked(true);
        refreshTokenRepository.save(stored);

        String newRawToken = UUID.randomUUID().toString();
        String newHash = sha256(newRawToken);
        long expiryMs = appProperties.getRefreshToken().getExpiryMs();

        RefreshToken newToken = new RefreshToken();
        newToken.setUserId(user.getId());
        newToken.setTokenHash(newHash);
        newToken.setExpiresAt(LocalDateTime.now().plusSeconds(expiryMs / 1000));
        newToken.setRevoked(false);
        refreshTokenRepository.save(newToken);

        String newAccessToken = jwtService.generateAccessToken(user);
        return new RefreshResult(newAccessToken, newRawToken);
    }

    // -------------------------------------------------------------------------
    // Logout
    // -------------------------------------------------------------------------

    @Override
    @Transactional
    public void logout(Long userId, String ipAddress) {
        // Revoke all active tokens for this user (covers all devices/sessions)
        refreshTokenRepository.revokeAllByUserId(userId);

        // Mandatory audit log
        auditLogService.log(userId, AuditAction.LOGOUT,
                "USER", userId, null, null, ipAddress);
    }

    // -------------------------------------------------------------------------
    // Forced revocation
    // -------------------------------------------------------------------------

    @Override
    @Transactional
    public void revokeAllTokensForUser(Long userId) {
        refreshTokenRepository.revokeAllByUserId(userId);
        log.info("Revoked all refresh tokens for user {}", userId);
    }

    @Override
    @Transactional
    public void revokeAllTokensForDealer(Long dealerId) {
        refreshTokenRepository.revokeAllByDealerId(dealerId);
        log.info("Revoked all refresh tokens for dealer {}", dealerId);
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private UserProfileResponse toProfile(User user) {
        return new UserProfileResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole().getName(),
                user.getDealer() != null ? user.getDealer().getId() : null,
                user.getDealer() != null ? user.getDealer().getName() : null
        );
    }

    /**
     * Computes the SHA-256 hash of a string.
     * Used to hash raw refresh tokens before storage.
     */
    private String sha256(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            // SHA-256 is guaranteed to be available in all JVMs
            throw new IllegalStateException("SHA-256 algorithm not available", e);
        }
    }
}

package com.dms.backend.service;

import com.dms.backend.dto.LoginRequest;
import com.dms.backend.dto.LoginResponse;
import com.dms.backend.dto.RefreshResult;

/**
 * Contract for authentication operations.
 *
 * <p>Implemented by {@code AuthServiceImpl}.
 */
public interface AuthService {

    /**
     * Authenticates a user with email and password.
     *
     * <p>On success: generates a JWT access token, creates and persists a refresh token,
     * writes a {@code LOGIN_SUCCESS} audit log entry, and returns the access token
     * with user profile data.
     *
     * <p>On failure: writes a {@code LOGIN_FAILURE} audit log entry and throws an
     * exception that results in HTTP 401. The error message never reveals whether
     * the email or password was incorrect.
     *
     * @param request   login credentials
     * @param ipAddress client IP address for audit logging
     * @return login response containing access token and user profile
     */
    LoginResponse login(LoginRequest request, String ipAddress);

    /**
     * Rotates a refresh token and issues a new JWT access token.
     *
     * <p>The old refresh token is revoked and a new one is created (rotation).
     * User and dealer status are re-checked at this point.
     *
     * @param rawRefreshToken the raw refresh token from the HttpOnly cookie
     * @param ipAddress       client IP address
     * @return {@link RefreshResult} containing the new access token and new raw refresh token
     */
    RefreshResult refresh(String rawRefreshToken, String ipAddress);

    /**
     * Logs out the user by revoking all their active refresh tokens.
     *
     * @param userId    the authenticated user's ID
     * @param ipAddress client IP address for audit logging
     */
    void logout(Long userId, String ipAddress);

    /**
     * Bulk-revokes all active refresh tokens for a specific user.
     *
     * <p>Called by {@code UserServiceImpl} when user status changes to
     * INACTIVE or BLOCKED, or when password is reset.
     *
     * @param userId the user whose tokens should be revoked
     */
    void revokeAllTokensForUser(Long userId);

    /**
     * Bulk-revokes all active refresh tokens for all users of a dealer.
     *
     * <p>Called by {@code DealerServiceImpl} when dealer status changes to
     * INACTIVE or SUSPENDED.
     *
     * @param dealerId the dealer whose users' tokens should be revoked
     */
    void revokeAllTokensForDealer(Long dealerId);
}

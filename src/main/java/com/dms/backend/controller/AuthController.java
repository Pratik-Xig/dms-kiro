package com.dms.backend.controller;

import com.dms.backend.config.AppProperties;
import com.dms.backend.dto.ApiResponse;
import com.dms.backend.dto.LoginRequest;
import com.dms.backend.dto.LoginResponse;
import com.dms.backend.dto.RefreshResult;
import com.dms.backend.entity.User;
import com.dms.backend.service.AuthService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * Handles authentication endpoints.
 *
 * <p>Controllers are thin — they receive the request, validate input,
 * call the service, set cookies, and return {@link ApiResponse}.
 * No business logic lives here.
 *
 * <p>Endpoints:
 * <ul>
 *   <li>{@code POST /api/v1/auth/login}   — authenticate and receive access token + refresh cookie</li>
 *   <li>{@code POST /api/v1/auth/refresh} — rotate refresh token, receive new access token</li>
 *   <li>{@code POST /api/v1/auth/logout}  — revoke refresh token, clear cookie</li>
 * </ul>
 */
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private static final String REFRESH_TOKEN_COOKIE = "refreshToken";

    private final AuthService authService;
    private final AppProperties appProperties;

    // -------------------------------------------------------------------------
    // Login
    // -------------------------------------------------------------------------

    /**
     * Authenticates a user and returns a JWT access token.
     *
     * <p>The refresh token is set as an HttpOnly, Secure, SameSite=Strict cookie.
     * It is never included in the response body.
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse) {

        String ipAddress = getClientIp(httpRequest);
        LoginResponse loginResponse = authService.login(request, ipAddress);

        // Set refresh token as HttpOnly cookie — never in response body
        setRefreshTokenCookie(httpResponse, loginResponse.getRawRefreshToken());

        // Clear the raw token from the response object before serialization
        loginResponse.setRawRefreshToken(null);

        return ResponseEntity.ok(ApiResponse.success("Login successful", loginResponse));
    }

    // -------------------------------------------------------------------------
    // Refresh
    // -------------------------------------------------------------------------

    /**
     * Rotates the refresh token and issues a new JWT access token.
     *
     * <p>Reads the refresh token from the HttpOnly cookie.
     * Returns the new access token in the response body.
     * Sets the new refresh token as a new HttpOnly cookie.
     */
    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<String>> refresh(
            @CookieValue(name = REFRESH_TOKEN_COOKIE, required = false) String rawRefreshToken,
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse) {

        if (rawRefreshToken == null || rawRefreshToken.isBlank()) {
            return ResponseEntity.status(401)
                    .body(ApiResponse.error("Refresh token is missing"));
        }

        String ipAddress = getClientIp(httpRequest);
        RefreshResult result = authService.refresh(rawRefreshToken, ipAddress);

        setRefreshTokenCookie(httpResponse, result.rawRefreshToken());

        return ResponseEntity.ok(ApiResponse.success("Token refreshed", result.accessToken()));
    }

    // -------------------------------------------------------------------------
    // Logout
    // -------------------------------------------------------------------------

    /**
     * Logs out the authenticated user by revoking all their refresh tokens.
     *
     * <p>Clears the refresh token cookie by setting Max-Age=0.
     */
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(
            @AuthenticationPrincipal User user,
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse) {

        String ipAddress = getClientIp(httpRequest);
        authService.logout(user.getId(), ipAddress);

        clearRefreshTokenCookie(httpResponse);

        return ResponseEntity.ok(ApiResponse.success("Logged out successfully", null));
    }

    // -------------------------------------------------------------------------
    // Cookie helpers
    // -------------------------------------------------------------------------

    private void setRefreshTokenCookie(HttpServletResponse response, String rawToken) {
        long maxAgeSeconds = appProperties.getRefreshToken().getExpiryMs() / 1000;
        boolean secure = appProperties.getCookie().isSecure();
        String sameSite = appProperties.getCookie().getSameSite();

        Cookie cookie = new Cookie(REFRESH_TOKEN_COOKIE, rawToken);
        cookie.setHttpOnly(true);
        cookie.setSecure(secure);
        cookie.setPath("/api/v1/auth");
        cookie.setMaxAge((int) maxAgeSeconds);
        response.addCookie(cookie);

        // Set SameSite via header — Jakarta Cookie API does not support SameSite directly
        String secureFlag = secure ? "; Secure" : "";
        response.addHeader("Set-Cookie",
                String.format("%s=%s; Path=/api/v1/auth; HttpOnly%s; SameSite=%s; Max-Age=%d",
                        REFRESH_TOKEN_COOKIE, rawToken, secureFlag, sameSite, maxAgeSeconds));
    }

    private void clearRefreshTokenCookie(HttpServletResponse response) {
        boolean secure = appProperties.getCookie().isSecure();
        String sameSite = appProperties.getCookie().getSameSite();

        Cookie cookie = new Cookie(REFRESH_TOKEN_COOKIE, "");
        cookie.setHttpOnly(true);
        cookie.setSecure(secure);
        cookie.setPath("/api/v1/auth");
        cookie.setMaxAge(0);
        response.addCookie(cookie);

        String secureFlag = secure ? "; Secure" : "";
        response.addHeader("Set-Cookie",
                String.format("%s=; Path=/api/v1/auth; HttpOnly%s; SameSite=%s; Max-Age=0",
                        REFRESH_TOKEN_COOKIE, secureFlag, sameSite));
    }

    private String getClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}

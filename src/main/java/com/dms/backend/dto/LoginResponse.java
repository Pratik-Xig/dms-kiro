package com.dms.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Response body for a successful login.
 *
 * <p>The refresh token is NOT included in the JSON response body —
 * {@code rawRefreshToken} is a transient field used only by {@code AuthController}
 * to set the HttpOnly cookie. It is never serialized to the client.
 *
 * <p>The access token is returned in the response body so the
 * frontend can store it in memory (not localStorage).
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponse {

    /** Short-lived JWT access token. Store in memory, not localStorage. */
    private String accessToken;

    /** Authenticated user's profile. */
    private UserProfileResponse user;

    /**
     * Raw refresh token — used by {@code AuthController} to set the HttpOnly cookie.
     * Annotated with {@code @JsonIgnore} so it is never serialized to the client.
     */
    @com.fasterxml.jackson.annotation.JsonIgnore
    private String rawRefreshToken;
}

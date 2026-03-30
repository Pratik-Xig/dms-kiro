package com.dms.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Minimal user profile included in the login response and the {@code GET /api/v1/users/me} endpoint.
 *
 * <p>Never includes {@code passwordHash} or any credential field.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserProfileResponse {

    private Long id;
    private String name;
    private String email;
    private String role;
    private Long dealerId;
    private String dealerName;
}

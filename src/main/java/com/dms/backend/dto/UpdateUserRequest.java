package com.dms.backend.dto;

import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Request body for updating a user's mutable profile fields.
 * All fields are optional — only non-null values are applied.
 *
 * <p>Email and password are NOT updated via this request.
 * Password changes go through the dedicated reset-password endpoint.
 */
@Getter
@Setter
@NoArgsConstructor
public class UpdateUserRequest {

    @Size(max = 100, message = "Name must not exceed 100 characters")
    private String name;
}

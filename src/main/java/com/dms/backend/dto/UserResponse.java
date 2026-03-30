package com.dms.backend.dto;

import com.dms.backend.enums.UserStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Response DTO for a {@link com.dms.backend.entity.User}.
 * Never includes {@code passwordHash} or any credential field.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {
    private Long id;
    private String name;
    private String email;
    private RoleResponse role;
    private Long dealerId;
    private String dealerName;
    private UserStatus status;
    private String createdAt;
}

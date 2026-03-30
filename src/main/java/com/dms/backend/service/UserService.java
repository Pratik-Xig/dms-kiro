package com.dms.backend.service;

import com.dms.backend.dto.ChangeUserStatusRequest;
import com.dms.backend.dto.CreateUserRequest;
import com.dms.backend.dto.PagedResponse;
import com.dms.backend.dto.ResetPasswordRequest;
import com.dms.backend.dto.UpdateUserRequest;
import com.dms.backend.dto.UserFilterRequest;
import com.dms.backend.dto.UserProfileResponse;
import com.dms.backend.dto.UserResponse;

/**
 * Contract for user-domain operations.
 *
 * <p>Includes admin/dealer user management operations plus current-user profile retrieval.
 * Implementation enforces RBAC, dealer isolation, audit logging, and soft-delete rules.
 */
public interface UserService {

    /** Creates a new user. */
    UserResponse createUser(CreateUserRequest request);

    /** Updates mutable user fields. */
    UserResponse updateUser(Long userId, UpdateUserRequest request);

    /** Changes user status (ACTIVE/INACTIVE/BLOCKED). */
    UserResponse changeUserStatus(Long userId, ChangeUserStatusRequest request);

    /** Soft-deletes a user by setting deletedAt. */
    void softDeleteUser(Long userId);

    /** Returns a user by ID (excluding soft-deleted records). */
    UserResponse findById(Long userId);

    /** Returns paginated users filtered by role/status/dealer scope. */
    PagedResponse<UserResponse> listUsers(UserFilterRequest request);

    /** Returns the currently authenticated user's profile. */
    UserProfileResponse getCurrentUser();

    /** Resets a user's password and revokes active refresh tokens. */
    void resetPassword(Long userId, ResetPasswordRequest request);
}

package com.dms.backend.service.impl;

import com.dms.backend.dto.ChangeUserStatusRequest;
import com.dms.backend.dto.CreateUserRequest;
import com.dms.backend.dto.PagedResponse;
import com.dms.backend.dto.ResetPasswordRequest;
import com.dms.backend.dto.UpdateUserRequest;
import com.dms.backend.dto.UserFilterRequest;
import com.dms.backend.dto.UserProfileResponse;
import com.dms.backend.dto.UserResponse;
import com.dms.backend.entity.Dealer;
import com.dms.backend.entity.Role;
import com.dms.backend.entity.User;
import com.dms.backend.enums.AuditAction;
import com.dms.backend.enums.UserSortField;
import com.dms.backend.enums.UserStatus;
import com.dms.backend.exception.BusinessRuleException;
import com.dms.backend.exception.DuplicateResourceException;
import com.dms.backend.exception.ForbiddenException;
import com.dms.backend.exception.ResourceNotFoundException;
import com.dms.backend.mapper.UserMapper;
import com.dms.backend.repository.DealerRepository;
import com.dms.backend.repository.RoleRepository;
import com.dms.backend.repository.UserPredicateBuilder;
import com.dms.backend.repository.UserRepository;
import com.dms.backend.service.AuditLogService;
import com.dms.backend.service.AuthService;
import com.dms.backend.service.PermissionService;
import com.dms.backend.service.UserService;
import com.dms.backend.util.PaginationUtil;
import com.dms.backend.util.RequestContextUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * User-domain service implementation.
 *
 * <p>Enforces two-step authorization for protected operations:
 * Step 1 coarse permission checks via {@link PermissionService},
 * Step 2 fine-grained dealer scope checks in this service.
 */
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private static final String MODULE_USER = "USER";

    private static final String ACTION_CREATE = "CREATE";
    private static final String ACTION_READ = "READ";
    private static final String ACTION_UPDATE = "UPDATE";
    private static final String ACTION_DELETE = "DELETE";

    private static final String ROLE_ADMIN = "ADMIN";
    private static final String ROLE_DEALER = "DEALER";
    private static final String ROLE_EMPLOYEE = "EMPLOYEE";

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final DealerRepository dealerRepository;
    private final UserMapper userMapper;
    private final UserPredicateBuilder userPredicateBuilder;
    private final PermissionService permissionService;
    private final RequestContextUtil requestContextUtil;
    private final PasswordEncoder passwordEncoder;
    private final AuthService authService;
    private final AuditLogService auditLogService;

    @Override
    @Transactional
    public UserResponse createUser(CreateUserRequest request) {
        User actor = requireAuthenticatedUser();
        String actorRole = normalizeRole(actor.getRole().getName());

        forbidEmployeeManagement(actorRole);
        requirePermission(actorRole, ACTION_CREATE);

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email already exists");
        }

        Role role = roleRepository.findById(request.getRoleId())
                .orElseThrow(() -> new ResourceNotFoundException("Role", request.getRoleId()));

        Dealer dealer = resolveDealerForCreate(actor, actorRole, role, request.getDealerId());

        User user = userMapper.toEntity(request);
        user.setEmail(request.getEmail().trim().toLowerCase());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setRole(role);
        user.setDealer(dealer);
        user.setStatus(UserStatus.ACTIVE);

        User saved = userRepository.save(user);

        // Create/update/delete user actions are required by domain requirements.
        // Existing enum set has no dedicated USER_CREATED action, so USER_PROFILE_UPDATED
        // is used as the closest available audit category.
        auditLogService.log(actor.getId(), AuditAction.USER_PROFILE_UPDATED,
                "USER", saved.getId(), null,
            "operation=create; email=" + saved.getEmail() + ", role=" + saved.getRole().getName(),
                null);

        return userMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public UserResponse updateUser(Long userId, UpdateUserRequest request) {
        User actor = requireAuthenticatedUser();
        String actorRole = normalizeRole(actor.getRole().getName());

        forbidEmployeeManagement(actorRole);
        requirePermission(actorRole, ACTION_UPDATE);

        User target = findActiveUser(userId);
        enforceScopeForTarget(actor, actorRole, target);

        String oldValue = "name=" + target.getName();
        userMapper.updateEntity(request, target);

        User saved = userRepository.save(target);

        auditLogService.log(actor.getId(), AuditAction.USER_PROFILE_UPDATED,
                "USER", saved.getId(), oldValue,
            "operation=update; name=" + saved.getName(), null);

        return userMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public UserResponse changeUserStatus(Long userId, ChangeUserStatusRequest request) {
        User actor = requireAuthenticatedUser();
        String actorRole = normalizeRole(actor.getRole().getName());

        forbidEmployeeManagement(actorRole);
        requirePermission(actorRole, ACTION_UPDATE);

        User target = findActiveUser(userId);
        enforceScopeForTarget(actor, actorRole, target);
        enforceDealerSelfRestriction(actor, actorRole, target, "change own status");

        UserStatus oldStatus = target.getStatus();
        target.setStatus(request.getStatus());

        User saved = userRepository.save(target);

        if (saved.getStatus() == UserStatus.INACTIVE || saved.getStatus() == UserStatus.BLOCKED) {
            authService.revokeAllTokensForUser(saved.getId());
        }

        // Mandatory audit action.
        auditLogService.log(actor.getId(), AuditAction.USER_STATUS_CHANGED,
                "USER", saved.getId(),
                "status=" + oldStatus,
                "status=" + saved.getStatus(), null);

        return userMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public void softDeleteUser(Long userId) {
        User actor = requireAuthenticatedUser();
        String actorRole = normalizeRole(actor.getRole().getName());

        requireAdminOnly(actorRole, "soft delete users");
        requirePermission(actorRole, ACTION_DELETE);

        User target = findActiveUser(userId);

        target.setDeletedAt(LocalDateTime.now());
        userRepository.save(target);

        auditLogService.log(actor.getId(), AuditAction.USER_PROFILE_UPDATED,
                "USER", target.getId(), "deletedAt=null",
            "operation=soft-delete; deletedAt=" + target.getDeletedAt(), null);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse findById(Long userId) {
        User actor = requireAuthenticatedUser();
        String actorRole = normalizeRole(actor.getRole().getName());

        forbidEmployeeManagement(actorRole);
        requirePermission(actorRole, ACTION_READ);

        User target = findActiveUser(userId);
        enforceScopeForTarget(actor, actorRole, target);

        return userMapper.toResponse(target);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<UserResponse> listUsers(UserFilterRequest request) {
        User actor = requireAuthenticatedUser();
        String actorRole = normalizeRole(actor.getRole().getName());

        forbidEmployeeManagement(actorRole);
        requirePermission(actorRole, ACTION_READ);

        UserFilterRequest effectiveFilter = copyFilter(request);

        // Dealer isolation: dealer users can list only within their own dealer scope.
        if (ROLE_DEALER.equals(actorRole)) {
            Long actorDealerId = actor.getDealer() != null ? actor.getDealer().getId() : null;
            if (actorDealerId == null) {
                throw new ForbiddenException("Dealer context missing");
            }
            effectiveFilter.setDealerId(actorDealerId);
        }

        Pageable pageable = PaginationUtil.toPageable(effectiveFilter, UserSortField.allowedValues());
        Page<User> page = userRepository.findAll(userPredicateBuilder.build(effectiveFilter), pageable);

        Page<UserResponse> mapped = page.map(userMapper::toResponse);
        return PaginationUtil.toPagedResponse(mapped);
    }

    @Override
    @Transactional(readOnly = true)
    public UserProfileResponse getCurrentUser() {
        User actor = requireAuthenticatedUser();

        // Clarification rule: employee can only access current-user profile endpoint.
        // Service method is available to all authenticated users.
        return new UserProfileResponse(
                actor.getId(),
                actor.getName(),
                actor.getEmail(),
                actor.getRole() != null ? actor.getRole().getName() : null,
                actor.getDealer() != null ? actor.getDealer().getId() : null,
                actor.getDealer() != null ? actor.getDealer().getName() : null
        );
    }

    @Override
    @Transactional
    public void resetPassword(Long userId, ResetPasswordRequest request) {
        User actor = requireAuthenticatedUser();
        String actorRole = normalizeRole(actor.getRole().getName());

        forbidEmployeeManagement(actorRole);
        requirePermission(actorRole, ACTION_UPDATE);

        User target = findActiveUser(userId);
        enforceScopeForTarget(actor, actorRole, target);
        enforceDealerSelfRestriction(actor, actorRole, target, "reset own password via management endpoint");

        target.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(target);

        // Mandatory revocation on password reset.
        authService.revokeAllTokensForUser(target.getId());

        // Mandatory audit action.
        auditLogService.log(actor.getId(), AuditAction.PASSWORD_RESET,
                "USER", target.getId(), null,
                "password reset and tokens revoked", null);
    }

    private Dealer resolveDealerForCreate(User actor, String actorRole, Role targetRole, Long requestedDealerId) {
        String targetRoleName = normalizeRole(targetRole.getName());

        if (ROLE_DEALER.equals(actorRole)) {
            if (!ROLE_EMPLOYEE.equals(targetRoleName)) {
                throw new ForbiddenException("Dealer can create only employee users");
            }
            Long actorDealerId = actor.getDealer() != null ? actor.getDealer().getId() : null;
            if (actorDealerId == null) {
                throw new ForbiddenException("Dealer context missing");
            }
            if (requestedDealerId != null && !actorDealerId.equals(requestedDealerId)) {
                throw new ForbiddenException("Cannot create users outside your dealer scope");
            }
            return dealerRepository.findByIdAndDeletedAtIsNull(actorDealerId)
                    .orElseThrow(() -> new ResourceNotFoundException("Dealer", actorDealerId));
        }

        if (ROLE_ADMIN.equals(actorRole)) {
            if (ROLE_ADMIN.equals(targetRoleName)) {
                if (requestedDealerId != null) {
                    throw new BusinessRuleException("Admin user must not have dealerId");
                }
                return null;
            }

            if (requestedDealerId == null) {
                throw new BusinessRuleException("Dealer ID is required for DEALER/EMPLOYEE user");
            }
            return dealerRepository.findByIdAndDeletedAtIsNull(requestedDealerId)
                    .orElseThrow(() -> new ResourceNotFoundException("Dealer", requestedDealerId));
        }

        throw new ForbiddenException("Role is not allowed to create users");
    }

    private void enforceScopeForTarget(User actor, String actorRole, User target) {
        if (ROLE_ADMIN.equals(actorRole)) {
            return;
        }

        if (!ROLE_DEALER.equals(actorRole)) {
            throw new ForbiddenException("Role is not allowed for user management");
        }

        Long actorDealerId = actor.getDealer() != null ? actor.getDealer().getId() : null;
        Long targetDealerId = target.getDealer() != null ? target.getDealer().getId() : null;

        if (actorDealerId == null || targetDealerId == null || !actorDealerId.equals(targetDealerId)) {
            throw new ForbiddenException("Cross-dealer access is not allowed");
        }

        // Dealer manages employees only (plus own self read/update paths if needed).
        String targetRole = normalizeRole(target.getRole().getName());
        if (!ROLE_EMPLOYEE.equals(targetRole) && !target.getId().equals(actor.getId())) {
            throw new ForbiddenException("Dealer can manage only employee users");
        }
    }

    private User findActiveUser(Long userId) {
        return userRepository.findByIdAndDeletedAtIsNull(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
    }

    private User requireAuthenticatedUser() {
        User actor = requestContextUtil.getCurrentUser();
        if (actor == null) {
            throw new ForbiddenException("Authentication required");
        }
        return actor;
    }

    private void requirePermission(String roleName, String action) {
        if (!permissionService.hasPermission(roleName, MODULE_USER, action)) {
            throw new ForbiddenException("Permission denied for action " + action + " on module USER");
        }
    }

    private void forbidEmployeeManagement(String roleName) {
        if (ROLE_EMPLOYEE.equals(roleName)) {
            throw new ForbiddenException("Employee can only access current user profile");
        }
    }

    private void requireAdminOnly(String roleName, String actionDescription) {
        if (!ROLE_ADMIN.equals(roleName)) {
            throw new ForbiddenException("Only ADMIN can " + actionDescription);
        }
    }

    private void enforceDealerSelfRestriction(User actor, String actorRole, User target, String actionDescription) {
        if (ROLE_DEALER.equals(actorRole) && target.getId().equals(actor.getId())) {
            throw new ForbiddenException("Dealer cannot " + actionDescription);
        }
    }

    private UserFilterRequest copyFilter(UserFilterRequest request) {
        UserFilterRequest copy = new UserFilterRequest();
        if (request == null) {
            return copy;
        }

        copy.setPage(request.getPage());
        copy.setSize(request.getSize());
        copy.setSortField(request.getSortField());
        copy.setSortDirection(request.getSortDirection());
        copy.setRoleId(request.getRoleId());
        copy.setStatus(request.getStatus());
        copy.setDealerId(request.getDealerId());
        return copy;
    }

    private String normalizeRole(String roleName) {
        return roleName == null ? "" : roleName.trim().toUpperCase();
    }
}

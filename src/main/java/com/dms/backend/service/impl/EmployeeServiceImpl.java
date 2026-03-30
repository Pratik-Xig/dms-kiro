package com.dms.backend.service.impl;

import com.dms.backend.dto.ChangeEmployeeUserStatusRequest;
import com.dms.backend.dto.CreateEmployeeRequest;
import com.dms.backend.dto.EmployeeFilterRequest;
import com.dms.backend.dto.EmployeeResponse;
import com.dms.backend.dto.PagedResponse;
import com.dms.backend.dto.UpdateEmployeeRequest;
import com.dms.backend.entity.Dealer;
import com.dms.backend.entity.Employee;
import com.dms.backend.entity.User;
import com.dms.backend.enums.AuditAction;
import com.dms.backend.enums.EmployeeSortField;
import com.dms.backend.enums.UserStatus;
import com.dms.backend.exception.DuplicateResourceException;
import com.dms.backend.exception.ForbiddenException;
import com.dms.backend.exception.ResourceNotFoundException;
import com.dms.backend.mapper.EmployeeMapper;
import com.dms.backend.repository.DealerRepository;
import com.dms.backend.repository.EmployeePredicateBuilder;
import com.dms.backend.repository.EmployeeRepository;
import com.dms.backend.repository.UserRepository;
import com.dms.backend.service.AuditLogService;
import com.dms.backend.service.AuthService;
import com.dms.backend.service.EmployeeService;
import com.dms.backend.service.PermissionService;
import com.dms.backend.util.PaginationUtil;
import com.dms.backend.util.RequestContextUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Employee-domain service implementation.
 *
 * <p>Locked design decisions:
 * <ul>
 *   <li>User.status is the only lifecycle status source of truth</li>
 *   <li>Employee.dealer and User.dealer must always match</li>
 *   <li>Manager relation is basic nullable id only</li>
 *   <li>Soft delete deactivates linked user and revokes tokens</li>
 * </ul>
 */
@Service
@RequiredArgsConstructor
public class EmployeeServiceImpl implements EmployeeService {

    private static final String MODULE_EMPLOYEE = "EMPLOYEE";

    private static final String ACTION_CREATE = "CREATE";
    private static final String ACTION_READ = "READ";
    private static final String ACTION_UPDATE = "UPDATE";
    private static final String ACTION_DELETE = "DELETE";

    private static final String ROLE_ADMIN = "ADMIN";
    private static final String ROLE_DEALER = "DEALER";
    private static final String ROLE_EMPLOYEE = "EMPLOYEE";

    private final EmployeeRepository employeeRepository;
    private final UserRepository userRepository;
    private final DealerRepository dealerRepository;
    private final EmployeeMapper employeeMapper;
    private final EmployeePredicateBuilder employeePredicateBuilder;
    private final PermissionService permissionService;
    private final RequestContextUtil requestContextUtil;
    private final AuthService authService;
    private final AuditLogService auditLogService;

    @Override
    @Transactional
    public EmployeeResponse createEmployee(CreateEmployeeRequest request) {
        User actor = requireAuthenticatedUser();
        String actorRole = normalizeRole(actor.getRole().getName());

        forbidEmployeeManagement(actorRole);
        requirePermission(actorRole, ACTION_CREATE);

        Dealer dealer = findActiveDealer(request.getDealerId());
        enforceDealerAccess(actor, actorRole, dealer.getId());

        User user = findActiveUser(request.getUserId());
        ensureEmployeeUser(user);
        ensureDealerConsistency(user, dealer);

        if (employeeRepository.existsByUserIdAndDeletedAtIsNull(user.getId())) {
            throw new DuplicateResourceException("Employee already exists for user id " + user.getId());
        }

        String normalizedCode = request.getEmployeeCode().trim().toUpperCase();
        if (employeeRepository.existsByEmployeeCode(normalizedCode)) {
            throw new DuplicateResourceException("Employee code already exists");
        }

        Employee employee = employeeMapper.toEntity(request);
        employee.setEmployeeCode(normalizedCode);
        employee.setUser(user);
        employee.setDealer(dealer);
        employee.setReportingManagerEmployeeId(
            validateReportingManager(request.getReportingManagerEmployeeId(), dealer.getId(), null));

        Employee saved = employeeRepository.save(employee);

        auditLogService.log(actor.getId(), AuditAction.USER_PROFILE_UPDATED,
                "EMPLOYEE", saved.getId(), null,
                "operation=create; employeeCode=" + saved.getEmployeeCode() + ", userId=" + user.getId(), null);

        return employeeMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public EmployeeResponse updateEmployee(Long employeeId, UpdateEmployeeRequest request) {
        User actor = requireAuthenticatedUser();
        String actorRole = normalizeRole(actor.getRole().getName());

        forbidEmployeeManagement(actorRole);
        requirePermission(actorRole, ACTION_UPDATE);

        Employee target = findActiveEmployee(employeeId);
        assertDealerConsistency(target);
        enforceDealerAccess(actor, actorRole, target.getDealer().getId());

        String oldValue = "designation=" + target.getDesignation() + ", department=" + target.getDepartment()
                + ", reportingManagerEmployeeId=" + target.getReportingManagerEmployeeId();

        employeeMapper.updateEntity(request, target);
        target.setReportingManagerEmployeeId(
            validateReportingManager(request.getReportingManagerEmployeeId(), target.getDealer().getId(), target.getId()));
        Employee saved = employeeRepository.save(target);

        auditLogService.log(actor.getId(), AuditAction.USER_PROFILE_UPDATED,
                "EMPLOYEE", saved.getId(), oldValue,
                "operation=update; designation=" + saved.getDesignation() + ", department=" + saved.getDepartment()
                        + ", reportingManagerEmployeeId=" + saved.getReportingManagerEmployeeId(),
                null);

        return employeeMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public EmployeeResponse changeEmployeeUserStatus(Long employeeId, ChangeEmployeeUserStatusRequest request) {
        User actor = requireAuthenticatedUser();
        String actorRole = normalizeRole(actor.getRole().getName());

        forbidEmployeeManagement(actorRole);
        requirePermission(actorRole, ACTION_UPDATE);

        Employee target = findActiveEmployee(employeeId);
        assertDealerConsistency(target);
        enforceDealerAccess(actor, actorRole, target.getDealer().getId());

        User linkedUser = target.getUser();
        UserStatus oldStatus = linkedUser.getStatus();
        linkedUser.setStatus(request.getStatus());
        userRepository.save(linkedUser);

        if (linkedUser.getStatus() == UserStatus.INACTIVE || linkedUser.getStatus() == UserStatus.BLOCKED) {
            authService.revokeAllTokensForUser(linkedUser.getId());
        }

        auditLogService.log(actor.getId(), AuditAction.USER_STATUS_CHANGED,
                "EMPLOYEE", target.getId(),
                "userStatus=" + oldStatus,
                "userStatus=" + linkedUser.getStatus(), null);

        return employeeMapper.toResponse(target);
    }

    @Override
    @Transactional
    public void softDeleteEmployee(Long employeeId) {
        User actor = requireAuthenticatedUser();
        String actorRole = normalizeRole(actor.getRole().getName());

        // Chosen delete rule: DEALER may soft-delete employees only within own dealer scope.
        // EMPLOYEE cannot delete; ADMIN can delete globally.
        forbidEmployeeManagement(actorRole);
        requirePermission(actorRole, ACTION_DELETE);

        Employee target = findActiveEmployee(employeeId);
        assertDealerConsistency(target);
        enforceDealerAccess(actor, actorRole, target.getDealer().getId());

        target.setDeletedAt(LocalDateTime.now());
        employeeRepository.save(target);

        User linkedUser = target.getUser();
        linkedUser.setStatus(UserStatus.INACTIVE);
        userRepository.save(linkedUser);

        authService.revokeAllTokensForUser(linkedUser.getId());

        auditLogService.log(actor.getId(), AuditAction.USER_PROFILE_UPDATED,
                "EMPLOYEE", target.getId(), "deletedAt=null",
                "operation=soft-delete; deletedAt=" + target.getDeletedAt() + "; linkedUserStatus=INACTIVE",
                null);
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeResponse findEmployeeById(Long employeeId) {
        User actor = requireAuthenticatedUser();
        String actorRole = normalizeRole(actor.getRole().getName());

        forbidEmployeeLookupExceptSelf(actorRole);
        requirePermission(actorRole, ACTION_READ);

        Employee target = findActiveEmployee(employeeId);
        assertDealerConsistency(target);

        if (ROLE_DEALER.equals(actorRole)) {
            enforceDealerAccess(actor, actorRole, target.getDealer().getId());
        }

        return employeeMapper.toResponse(target);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<EmployeeResponse> searchEmployees(EmployeeFilterRequest request) {
        User actor = requireAuthenticatedUser();
        String actorRole = normalizeRole(actor.getRole().getName());

        forbidEmployeeLookupExceptSelf(actorRole);
        requirePermission(actorRole, ACTION_READ);

        EmployeeFilterRequest effective = copyFilter(request);

        if (ROLE_DEALER.equals(actorRole)) {
            Long actorDealerId = actor.getDealer() != null ? actor.getDealer().getId() : null;
            if (actorDealerId == null) {
                throw new ForbiddenException("Dealer context missing");
            }
            effective.setDealerId(actorDealerId);
        }

        Pageable pageable = PaginationUtil.toPageable(effective, EmployeeSortField.allowedValues());
        Page<Employee> page = employeeRepository.findAll(employeePredicateBuilder.build(effective), pageable);
        Page<EmployeeResponse> mapped = page.map(employeeMapper::toResponse);

        return PaginationUtil.toPagedResponse(mapped);
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeResponse findMyEmployeeProfile() {
        User actor = requireAuthenticatedUser();
        String actorRole = normalizeRole(actor.getRole().getName());

        // GET /employees/me is the only employee-accessible employee endpoint and
        // intentionally does not require general EMPLOYEE module READ permission.
        if (!ROLE_EMPLOYEE.equals(actorRole)) {
            throw new ForbiddenException("Only EMPLOYEE can access own employee profile endpoint");
        }

        Employee me = employeeRepository.findByUserIdAndDeletedAtIsNull(actor.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Employee profile not found for current user"));

        assertDealerConsistency(me);
        return employeeMapper.toResponse(me);
    }

    private Employee findActiveEmployee(Long employeeId) {
        return employeeRepository.findByIdAndDeletedAtIsNull(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", employeeId));
    }

    private User findActiveUser(Long userId) {
        return userRepository.findByIdAndDeletedAtIsNull(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
    }

    private Dealer findActiveDealer(Long dealerId) {
        return dealerRepository.findByIdAndDeletedAtIsNull(dealerId)
                .orElseThrow(() -> new ResourceNotFoundException("Dealer", dealerId));
    }

    private void ensureEmployeeUser(User user) {
        String role = normalizeRole(user.getRole().getName());
        if (!ROLE_EMPLOYEE.equals(role)) {
            throw new ForbiddenException("Linked user must have EMPLOYEE role");
        }
    }

    private void ensureDealerConsistency(User user, Dealer dealer) {
        Long userDealerId = user.getDealer() != null ? user.getDealer().getId() : null;
        if (userDealerId == null || !userDealerId.equals(dealer.getId())) {
            throw new ForbiddenException("User dealer and employee dealer must match");
        }
    }

    private void assertDealerConsistency(Employee employee) {
        Long employeeDealerId = employee.getDealer() != null ? employee.getDealer().getId() : null;
        Long userDealerId = employee.getUser() != null && employee.getUser().getDealer() != null
                ? employee.getUser().getDealer().getId() : null;

        if (employeeDealerId == null || userDealerId == null || !employeeDealerId.equals(userDealerId)) {
            throw new ForbiddenException("Employee dealer and linked user dealer are inconsistent");
        }
    }

    private void enforceDealerAccess(User actor, String actorRole, Long targetDealerId) {
        if (ROLE_ADMIN.equals(actorRole)) {
            return;
        }
        if (!ROLE_DEALER.equals(actorRole)) {
            throw new ForbiddenException("Role is not allowed for employee management");
        }

        Long actorDealerId = actor.getDealer() != null ? actor.getDealer().getId() : null;
        if (actorDealerId == null || targetDealerId == null || !actorDealerId.equals(targetDealerId)) {
            throw new ForbiddenException("Cross-dealer access is not allowed");
        }
    }

    private User requireAuthenticatedUser() {
        User actor = requestContextUtil.getCurrentUser();
        if (actor == null) {
            throw new ForbiddenException("Authentication required");
        }
        return actor;
    }

    private void requirePermission(String roleName, String action) {
        if (!permissionService.hasPermission(roleName, MODULE_EMPLOYEE, action)) {
            throw new ForbiddenException("Permission denied for action " + action + " on module EMPLOYEE");
        }
    }

    private void forbidEmployeeManagement(String roleName) {
        if (ROLE_EMPLOYEE.equals(roleName)) {
            throw new ForbiddenException("Employee cannot use employee management operations");
        }
    }

    private void forbidEmployeeLookupExceptSelf(String roleName) {
        if (ROLE_EMPLOYEE.equals(roleName)) {
            throw new ForbiddenException("Employee can only access own employee profile");
        }
    }

    private EmployeeFilterRequest copyFilter(EmployeeFilterRequest request) {
        EmployeeFilterRequest copy = new EmployeeFilterRequest();
        if (request == null) {
            return copy;
        }

        copy.setPage(request.getPage());
        copy.setSize(request.getSize());
        copy.setSortField(request.getSortField());
        copy.setSortDirection(request.getSortDirection());
        copy.setDealerId(request.getDealerId());
        copy.setUserStatus(request.getUserStatus());
        copy.setDepartment(request.getDepartment());
        copy.setDesignation(request.getDesignation());
        return copy;
    }

    private String normalizeRole(String roleName) {
        return roleName == null ? "" : roleName.trim().toUpperCase();
    }

    private Long validateReportingManager(Long managerEmployeeId, Long dealerId, Long selfEmployeeId) {
        if (managerEmployeeId == null) {
            return null;
        }

        Employee manager = employeeRepository.findByIdAndDeletedAtIsNull(managerEmployeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Reporting manager employee", managerEmployeeId));

        Long managerDealerId = manager.getDealer() != null ? manager.getDealer().getId() : null;
        if (managerDealerId == null || !managerDealerId.equals(dealerId)) {
            throw new ForbiddenException("Reporting manager must belong to the same dealer");
        }

        if (selfEmployeeId != null && selfEmployeeId.equals(managerEmployeeId)) {
            throw new ForbiddenException("Employee cannot be their own reporting manager");
        }

        return managerEmployeeId;
    }
}

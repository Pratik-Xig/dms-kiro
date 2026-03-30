package com.dms.backend.service.impl;

import com.dms.backend.dto.ChangeDealerStatusRequest;
import com.dms.backend.dto.CreateDealerRequest;
import com.dms.backend.dto.DealerFilterRequest;
import com.dms.backend.dto.DealerResponse;
import com.dms.backend.dto.PagedResponse;
import com.dms.backend.dto.UpdateDealerRequest;
import com.dms.backend.entity.Dealer;
import com.dms.backend.entity.User;
import com.dms.backend.enums.AuditAction;
import com.dms.backend.enums.DealerSortField;
import com.dms.backend.enums.DealerStatus;
import com.dms.backend.exception.DuplicateResourceException;
import com.dms.backend.exception.ForbiddenException;
import com.dms.backend.exception.ResourceNotFoundException;
import com.dms.backend.mapper.DealerMapper;
import com.dms.backend.repository.DealerPredicateBuilder;
import com.dms.backend.repository.DealerRepository;
import com.dms.backend.service.AuditLogService;
import com.dms.backend.service.AuthService;
import com.dms.backend.service.DealerService;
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
 * Dealer-domain service implementation.
 *
 * <p>Access boundaries:
 * <ul>
 *   <li>ADMIN: create, update, change status, soft delete, list, find by id</li>
 *   <li>DEALER: find own dealer by id only</li>
 *   <li>EMPLOYEE: no dealer-management operations</li>
 * </ul>
 */
@Service
@RequiredArgsConstructor
public class DealerServiceImpl implements DealerService {

    private static final String MODULE_DEALER = "DEALER";

    private static final String ACTION_CREATE = "CREATE";
    private static final String ACTION_READ = "READ";
    private static final String ACTION_UPDATE = "UPDATE";
    private static final String ACTION_DELETE = "DELETE";

    private static final String ROLE_ADMIN = "ADMIN";
    private static final String ROLE_DEALER = "DEALER";
    private static final String ROLE_EMPLOYEE = "EMPLOYEE";

    private final DealerRepository dealerRepository;
    private final DealerMapper dealerMapper;
    private final DealerPredicateBuilder dealerPredicateBuilder;
    private final PermissionService permissionService;
    private final RequestContextUtil requestContextUtil;
    private final AuthService authService;
    private final AuditLogService auditLogService;

    @Override
    @Transactional
    public DealerResponse createDealer(CreateDealerRequest request) {
        User actor = requireAuthenticatedUser();
        String actorRole = normalizeRole(actor.getRole().getName());

        requireAdminOnly(actorRole, "create dealers");
        requirePermission(actorRole, ACTION_CREATE);

        String normalizedCode = request.getCode().trim().toUpperCase();
        if (dealerRepository.existsByCode(normalizedCode)) {
            throw new DuplicateResourceException("Dealer code already exists");
        }

        Dealer dealer = dealerMapper.toEntity(request);
        dealer.setCode(normalizedCode);
        dealer.setStatus(DealerStatus.ACTIVE);

        Dealer saved = dealerRepository.save(dealer);

        auditLogService.log(actor.getId(), AuditAction.DEALER_PROFILE_UPDATED,
                "DEALER", saved.getId(), null,
                "operation=create; code=" + saved.getCode() + ", name=" + saved.getName(), null);

        return dealerMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public DealerResponse updateDealer(Long dealerId, UpdateDealerRequest request) {
        User actor = requireAuthenticatedUser();
        String actorRole = normalizeRole(actor.getRole().getName());

        requireAdminOnly(actorRole, "update dealers");
        requirePermission(actorRole, ACTION_UPDATE);

        Dealer target = findActiveDealer(dealerId);
        String oldValue = "name=" + target.getName() + ", address=" + target.getAddress()
                + ", contactEmail=" + target.getContactEmail() + ", contactPhone=" + target.getContactPhone();

        dealerMapper.updateEntity(request, target);
        Dealer saved = dealerRepository.save(target);

        auditLogService.log(actor.getId(), AuditAction.DEALER_PROFILE_UPDATED,
                "DEALER", saved.getId(), oldValue,
                "operation=update; name=" + saved.getName() + ", address=" + saved.getAddress()
                        + ", contactEmail=" + saved.getContactEmail() + ", contactPhone=" + saved.getContactPhone(),
                null);

        return dealerMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public DealerResponse changeDealerStatus(Long dealerId, ChangeDealerStatusRequest request) {
        User actor = requireAuthenticatedUser();
        String actorRole = normalizeRole(actor.getRole().getName());

        requireAdminOnly(actorRole, "change dealer status");
        requirePermission(actorRole, ACTION_UPDATE);

        Dealer target = findActiveDealer(dealerId);
        DealerStatus oldStatus = target.getStatus();

        target.setStatus(request.getStatus());
        Dealer saved = dealerRepository.save(target);

        if (saved.getStatus() == DealerStatus.INACTIVE || saved.getStatus() == DealerStatus.SUSPENDED) {
            authService.revokeAllTokensForDealer(saved.getId());
        }

        auditLogService.log(actor.getId(), AuditAction.DEALER_STATUS_CHANGED,
                "DEALER", saved.getId(),
                "status=" + oldStatus,
                "status=" + saved.getStatus(), null);

        return dealerMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public void softDeleteDealer(Long dealerId) {
        User actor = requireAuthenticatedUser();
        String actorRole = normalizeRole(actor.getRole().getName());

        requireAdminOnly(actorRole, "soft delete dealers");
        requirePermission(actorRole, ACTION_DELETE);

        Dealer target = findActiveDealer(dealerId);
        target.setDeletedAt(LocalDateTime.now());
        dealerRepository.save(target);

        authService.revokeAllTokensForDealer(target.getId());

        auditLogService.log(actor.getId(), AuditAction.DEALER_PROFILE_UPDATED,
                "DEALER", target.getId(), "deletedAt=null",
                "operation=soft-delete; deletedAt=" + target.getDeletedAt(), null);
    }

    @Override
    @Transactional(readOnly = true)
    public DealerResponse findById(Long dealerId) {
        User actor = requireAuthenticatedUser();
        String actorRole = normalizeRole(actor.getRole().getName());

        forbidEmployee(actorRole);
        requirePermission(actorRole, ACTION_READ);

        Dealer dealer = findActiveDealer(dealerId);

        if (ROLE_DEALER.equals(actorRole)) {
            Long actorDealerId = actor.getDealer() != null ? actor.getDealer().getId() : null;
            if (actorDealerId == null || !actorDealerId.equals(dealer.getId())) {
                throw new ForbiddenException("Dealer can access only own dealer record");
            }
        }

        return dealerMapper.toResponse(dealer);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<DealerResponse> listDealers(DealerFilterRequest request) {
        User actor = requireAuthenticatedUser();
        String actorRole = normalizeRole(actor.getRole().getName());

        requireAdminOnly(actorRole, "list dealers");
        requirePermission(actorRole, ACTION_READ);

        DealerFilterRequest effective = copyFilter(request);

        Pageable pageable = PaginationUtil.toPageable(effective, DealerSortField.allowedValues());
        Page<Dealer> page = dealerRepository.findAll(dealerPredicateBuilder.build(effective), pageable);
        Page<DealerResponse> mapped = page.map(dealerMapper::toResponse);

        return PaginationUtil.toPagedResponse(mapped);
    }

    private Dealer findActiveDealer(Long dealerId) {
        return dealerRepository.findByIdAndDeletedAtIsNull(dealerId)
                .orElseThrow(() -> new ResourceNotFoundException("Dealer", dealerId));
    }

    /**
     * Internal helper for service-level code lookup only.
     */
    @Transactional(readOnly = true)
    protected Dealer findActiveDealerByCode(String code) {
        return dealerRepository.findByCodeAndDeletedAtIsNull(code)
                .orElseThrow(() -> new ResourceNotFoundException("Dealer code not found: " + code));
    }

    private User requireAuthenticatedUser() {
        User actor = requestContextUtil.getCurrentUser();
        if (actor == null) {
            throw new ForbiddenException("Authentication required");
        }
        return actor;
    }

    private void requirePermission(String roleName, String action) {
        if (!permissionService.hasPermission(roleName, MODULE_DEALER, action)) {
            throw new ForbiddenException("Permission denied for action " + action + " on module DEALER");
        }
    }

    private void requireAdminOnly(String roleName, String actionDescription) {
        if (!ROLE_ADMIN.equals(roleName)) {
            throw new ForbiddenException("Only ADMIN can " + actionDescription);
        }
    }

    private void forbidEmployee(String roleName) {
        if (ROLE_EMPLOYEE.equals(roleName)) {
            throw new ForbiddenException("Employee is not allowed to access dealer operations");
        }
    }

    private DealerFilterRequest copyFilter(DealerFilterRequest request) {
        DealerFilterRequest copy = new DealerFilterRequest();
        if (request == null) {
            return copy;
        }

        copy.setPage(request.getPage());
        copy.setSize(request.getSize());
        copy.setSortField(request.getSortField());
        copy.setSortDirection(request.getSortDirection());
        copy.setStatus(request.getStatus());
        return copy;
    }

    private String normalizeRole(String roleName) {
        return roleName == null ? "" : roleName.trim().toUpperCase();
    }
}

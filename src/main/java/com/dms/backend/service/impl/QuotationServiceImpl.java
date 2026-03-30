package com.dms.backend.service.impl;

import com.dms.backend.dto.AcceptQuotationRequest;
import com.dms.backend.dto.CreateQuotationRequest;
import com.dms.backend.dto.QuotationFilterRequest;
import com.dms.backend.dto.QuotationResponse;
import com.dms.backend.dto.PagedResponse;
import com.dms.backend.dto.RejectQuotationRequest;
import com.dms.backend.dto.UpdateQuotationRequest;
import com.dms.backend.entity.Customer;
import com.dms.backend.entity.Employee;
import com.dms.backend.entity.Lead;
import com.dms.backend.entity.Quotation;
import com.dms.backend.entity.User;
import com.dms.backend.enums.AuditAction;
import com.dms.backend.enums.LeadStage;
import com.dms.backend.enums.QuotationSortField;
import com.dms.backend.enums.QuotationStatus;
import com.dms.backend.enums.UserStatus;
import com.dms.backend.exception.DuplicateResourceException;
import com.dms.backend.exception.ForbiddenException;
import com.dms.backend.exception.ResourceNotFoundException;
import com.dms.backend.mapper.QuotationMapper;
import com.dms.backend.repository.CustomerRepository;
import com.dms.backend.repository.EmployeeRepository;
import com.dms.backend.repository.LeadRepository;
import com.dms.backend.repository.QuotationPredicateBuilder;
import com.dms.backend.repository.QuotationRepository;
import com.dms.backend.service.AuditLogService;
import com.dms.backend.service.PermissionService;
import com.dms.backend.service.QuotationService;
import com.dms.backend.util.PaginationUtil;
import com.dms.backend.util.RequestContextUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

/**
 * Quotation-domain service implementation.
 *
 * <p>Locked design constraints:
 * <ul>
 *   <li>Quotation must always belong to a Lead and Customer</li>
 *   <li>dealerId must match lead.dealerId and customer.dealerId</li>
 *   <li>Single editable row with version tracking</li>
 *   <li>finalAmount always calculated in service, never from request</li>
 *   <li>Status machine: DRAFT → QUOTED/REJECTED/EXPIRED; QUOTED → ACCEPTED/REJECTED/EXPIRED;
 *       ACCEPTED → CONVERTED_TO_BOOKING; Terminal: REJECTED/EXPIRED/CONVERTED_TO_BOOKING</li>
 *   <li>Quotation creation only for QUALIFIED or NEGOTIATION lead stages</li>
 *   <li>EMPLOYEE can create only for self-assigned leads</li>
 * </ul>
 */
@Service
@RequiredArgsConstructor
public class QuotationServiceImpl implements QuotationService {

    private static final String MODULE_QUOTATION = "QUOTATION";

    private static final String ACTION_CREATE = "CREATE";
    private static final String ACTION_READ = "READ";
    private static final String ACTION_UPDATE = "UPDATE";
    private static final String ACTION_DELETE = "DELETE";

    private static final String ROLE_ADMIN = "ADMIN";
    private static final String ROLE_DEALER = "DEALER";
    private static final String ROLE_EMPLOYEE = "EMPLOYEE";

    private final QuotationRepository quotationRepository;
    private final LeadRepository leadRepository;
    private final CustomerRepository customerRepository;
    private final EmployeeRepository employeeRepository;
    private final QuotationMapper quotationMapper;
    private final QuotationPredicateBuilder quotationPredicateBuilder;
    private final PermissionService permissionService;
    private final RequestContextUtil requestContextUtil;
    private final AuditLogService auditLogService;

    @Override
    @Transactional
    public QuotationResponse createQuotation(CreateQuotationRequest request) {
        User actor = requireAuthenticatedUser();
        String actorRole = normalizeRole(actor.getRole().getName());
        requirePermission(actorRole, ACTION_CREATE);

        Lead lead = findActiveLead(request.getLeadId());
        validateLeadStageForQuotation(lead);

        Customer customer = findActiveCustomer(request.getCustomerId());
        Long leadDealerId = lead.getDealer() != null ? lead.getDealer().getId() : null;
        Long customerDealerId = customer.getDealer() != null ? customer.getDealer().getId() : null;

        if (leadDealerId == null || customerDealerId == null || !leadDealerId.equals(customerDealerId)) {
            throw new ForbiddenException("Lead and customer must belong to the same dealer");
        }

        if (request.getDealerId() != null && !request.getDealerId().equals(leadDealerId)) {
            throw new ForbiddenException("Quotation dealerId must match lead dealer");
        }

        enforceDealerScopeForActor(actor, actorRole, leadDealerId);

        Employee assignee = resolveCreateAssignee(actor, actorRole, leadDealerId, request.getAssignedEmployeeId());

        String quotationCode = normalizeCode(request.getQuotationCode());
        if (quotationCode != null && quotationRepository.existsByDealerIdAndQuotationCodeAndDeletedAtIsNull(leadDealerId, quotationCode)) {
            throw new DuplicateResourceException("Active quotation with this quotationCode already exists in dealer scope");
        }

        Quotation quotation = quotationMapper.toEntity(request);
        quotation.setLead(lead);
        quotation.setCustomer(customer);
        quotation.setDealer(lead.getDealer());
        
        // Explicit dealer validation: lead and customer must have same dealer
        Long leadDealerId2 = lead.getDealer() != null ? lead.getDealer().getId() : null;
        Long customerDealerId2 = customer.getDealer() != null ? customer.getDealer().getId() : null;
        if (leadDealerId2 == null || customerDealerId2 == null || !leadDealerId2.equals(customerDealerId2)) {
            throw new ForbiddenException("Dealer mismatch between lead and customer");
        }
        
        quotation.setAssignedEmployee(assignee);
        quotation.setQuotationCode(quotationCode);
        quotation.setStatus(QuotationStatus.DRAFT);
        quotation.setVersion(1);
        quotation.setFinalAmount(calculateFinalAmount(request.getTotalAmount(), request.getDiscountAmount(), request.getTaxPercentage()));

        Quotation saved = quotationRepository.save(quotation);

        auditLogService.log(actor.getId(), AuditAction.QUOTATION_CREATED,
                "QUOTATION", saved.getId(), null,
                "operation=create; leadId=" + lead.getId() + "; customerId=" + customer.getId()
                        + "; assignedEmployeeId=" + (saved.getAssignedEmployee() != null ? saved.getAssignedEmployee().getId() : null)
                        + "; status=" + saved.getStatus(),
                null);

        return quotationMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public QuotationResponse updateQuotation(Long quotationId, UpdateQuotationRequest request) {
        User actor = requireAuthenticatedUser();
        String actorRole = normalizeRole(actor.getRole().getName());
        requirePermission(actorRole, ACTION_UPDATE);

        Quotation quotation = findActiveQuotation(quotationId);
        enforceQuotationAccess(actor, actorRole, quotation, true);
        assertNotTerminal(quotation);
        assertNotConverted(quotation);

        String oldValue = "totalAmount=" + quotation.getTotalAmount() + "; discountAmount=" + quotation.getDiscountAmount()
                + "; taxPercentage=" + quotation.getTaxPercentage() + "; finalAmount=" + quotation.getFinalAmount();

        quotationMapper.updateEntity(request, quotation);

        // Recalculate finalAmount in service (never trust from request)
        BigDecimal newFinalAmount = calculateFinalAmount(quotation.getTotalAmount(), quotation.getDiscountAmount(), quotation.getTaxPercentage());
        quotation.setFinalAmount(newFinalAmount);

        // Increment version on meaningful update
        quotation.setVersion(quotation.getVersion() + 1);

        Quotation saved = quotationRepository.save(quotation);

        auditLogService.log(actor.getId(), AuditAction.QUOTATION_REVISED,
                "QUOTATION", saved.getId(), oldValue,
                "operation=update; totalAmount=" + saved.getTotalAmount() + "; discountAmount=" + saved.getDiscountAmount()
                        + "; taxPercentage=" + saved.getTaxPercentage() + "; finalAmount=" + saved.getFinalAmount()
                        + "; version=" + saved.getVersion(),
                null);

        return quotationMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public QuotationResponse acceptQuotation(Long quotationId, AcceptQuotationRequest request) {
        User actor = requireAuthenticatedUser();
        String actorRole = normalizeRole(actor.getRole().getName());
        requirePermission(actorRole, ACTION_UPDATE);

        Quotation quotation = findActiveQuotation(quotationId);
        enforceQuotationAccess(actor, actorRole, quotation, true);

        if (quotation.getStatus() != QuotationStatus.DRAFT && quotation.getStatus() != QuotationStatus.QUOTED) {
            throw new ForbiddenException("Quotation status must be DRAFT or QUOTED to accept");
        }

        QuotationStatus oldStatus = quotation.getStatus();
        quotation.setStatus(QuotationStatus.ACCEPTED);
        quotation.setVersion(quotation.getVersion() + 1);

        Quotation saved = quotationRepository.save(quotation);

        auditLogService.log(actor.getId(), AuditAction.QUOTATION_ACCEPTED,
                "QUOTATION", saved.getId(),
                "status=" + oldStatus,
                "status=" + saved.getStatus() + "; version=" + saved.getVersion(),
                null);

        return quotationMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public QuotationResponse rejectQuotation(Long quotationId, RejectQuotationRequest request) {
        User actor = requireAuthenticatedUser();
        String actorRole = normalizeRole(actor.getRole().getName());
        requirePermission(actorRole, ACTION_UPDATE);

        Quotation quotation = findActiveQuotation(quotationId);
        enforceQuotationAccess(actor, actorRole, quotation, true);
        assertNotConverted(quotation);

        if (isTerminal(quotation.getStatus())) {
            throw new ForbiddenException("Quotation is in terminal stage and cannot be rejected");
        }

        QuotationStatus oldStatus = quotation.getStatus();
        quotation.setStatus(QuotationStatus.REJECTED);
        quotation.setVersion(quotation.getVersion() + 1);

        Quotation saved = quotationRepository.save(quotation);

        auditLogService.log(actor.getId(), AuditAction.QUOTATION_REJECTED,
                "QUOTATION", saved.getId(),
                "status=" + oldStatus,
                "status=" + saved.getStatus() + "; version=" + saved.getVersion(),
                null);

        return quotationMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public QuotationResponse findQuotationById(Long quotationId) {
        User actor = requireAuthenticatedUser();
        String actorRole = normalizeRole(actor.getRole().getName());
        requirePermission(actorRole, ACTION_READ);

        Quotation quotation = findActiveQuotation(quotationId);
        enforceQuotationAccess(actor, actorRole, quotation, false);

        return quotationMapper.toResponse(quotation);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<QuotationResponse> searchQuotations(QuotationFilterRequest request) {
        User actor = requireAuthenticatedUser();
        String actorRole = normalizeRole(actor.getRole().getName());
        requirePermission(actorRole, ACTION_READ);

        QuotationFilterRequest effective = copyFilter(request);

        if (ROLE_DEALER.equals(actorRole)) {
            Long actorDealerId = actor.getDealer() != null ? actor.getDealer().getId() : null;
            if (actorDealerId == null) {
                throw new ForbiddenException("Dealer context missing");
            }
            effective.setDealerId(actorDealerId);
        }

        if (ROLE_EMPLOYEE.equals(actorRole)) {
            Employee actorEmployee = findActiveEmployeeByUser(actor.getId());
            effective.setDealerId(actorEmployee.getDealer().getId());
            // Employee sees only quotations for self-assigned leads via QueryDSL
            effective.setAssignedEmployeeId(actorEmployee.getId());
        }

        Pageable pageable = PaginationUtil.toPageable(effective, QuotationSortField.allowedValues());
        Page<Quotation> page = quotationRepository.findAll(quotationPredicateBuilder.build(effective), pageable);

        Page<QuotationResponse> mapped = page.map(quotationMapper::toResponse);

        return PaginationUtil.toPagedResponse(mapped);
    }

    @Override
    @Transactional
    public void softDeleteQuotation(Long quotationId) {
        User actor = requireAuthenticatedUser();
        String actorRole = normalizeRole(actor.getRole().getName());
        requirePermission(actorRole, ACTION_DELETE);

        if (ROLE_EMPLOYEE.equals(actorRole)) {
            throw new ForbiddenException("EMPLOYEE cannot soft-delete quotations");
        }

        Quotation quotation = findActiveQuotation(quotationId);
        enforceQuotationAccess(actor, actorRole, quotation, false);

        quotation.setDeletedAt(LocalDateTime.now());
        quotationRepository.save(quotation);

        auditLogService.log(actor.getId(), AuditAction.QUOTATION_SOFT_DELETED,
                "QUOTATION", quotation.getId(),
                "deletedAt=null",
                "operation=soft-delete; deletedAt=" + quotation.getDeletedAt(),
                null);
    }

    private void enforceQuotationAccess(User actor, String actorRole, Quotation quotation, boolean employeeWriteCheck) {
        if (ROLE_ADMIN.equals(actorRole)) {
            return;
        }

        Long actorDealerId = actor.getDealer() != null ? actor.getDealer().getId() : null;
        Long quotationDealerId = quotation.getDealer() != null ? quotation.getDealer().getId() : null;
        if (actorDealerId == null || quotationDealerId == null || !actorDealerId.equals(quotationDealerId)) {
            throw new ForbiddenException("Cross-dealer access is not allowed");
        }

        if (ROLE_DEALER.equals(actorRole)) {
            return;
        }

        if (ROLE_EMPLOYEE.equals(actorRole)) {
            Lead lead = quotation.getLead();
            if (lead == null) {
                throw new ForbiddenException("Quotation lead is missing");
            }

            Employee leadAssignee = lead.getAssignedEmployee();
            if (leadAssignee == null) {
                throw new ForbiddenException("EMPLOYEE can access only quotations for assigned leads");
            }

            Employee actorEmployee = findActiveEmployeeByUser(actor.getId());
            if (!leadAssignee.getId().equals(actorEmployee.getId())) {
                throw new ForbiddenException("EMPLOYEE can access only quotations for self-assigned leads");
            }

            if (employeeWriteCheck) {
                // Employee can write only to non-terminal quotations
                if (isTerminal(quotation.getStatus())) {
                    throw new ForbiddenException("EMPLOYEE cannot modify terminal quotations");
                }
            }
            return;
        }

        throw new ForbiddenException("Role is not allowed for quotation operations");
    }

    private void enforceDealerScopeForActor(User actor, String actorRole, Long targetDealerId) {
        if (ROLE_ADMIN.equals(actorRole)) {
            return;
        }

        Long actorDealerId = actor.getDealer() != null ? actor.getDealer().getId() : null;
        if (actorDealerId == null || !actorDealerId.equals(targetDealerId)) {
            throw new ForbiddenException("Cross-dealer access is not allowed");
        }
    }

    private Employee resolveCreateAssignee(User actor, String actorRole, Long dealerId, Long requestedAssigneeId) {
        if (ROLE_EMPLOYEE.equals(actorRole)) {
            Employee actorEmployee = findActiveEmployeeByUser(actor.getId());
            Long actorEmployeeDealerId = actorEmployee.getDealer() != null ? actorEmployee.getDealer().getId() : null;
            if (actorEmployeeDealerId == null || !actorEmployeeDealerId.equals(dealerId)) {
                throw new ForbiddenException("Employee dealer scope mismatch");
            }
            if (requestedAssigneeId != null && !requestedAssigneeId.equals(actorEmployee.getId())) {
                throw new ForbiddenException("EMPLOYEE can only assign quotation to self during create");
            }
            return actorEmployee;
        }

        if (requestedAssigneeId == null) {
            return null;
        }

        return validateAssignee(requestedAssigneeId, dealerId);
    }

    private Employee validateAssignee(Long employeeId, Long dealerId) {
        Employee employee = employeeRepository.findByIdAndDeletedAtIsNull(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", employeeId));

        Long employeeDealerId = employee.getDealer() != null ? employee.getDealer().getId() : null;
        if (employeeDealerId == null || !employeeDealerId.equals(dealerId)) {
            throw new ForbiddenException("Assigned employee must belong to the same dealer");
        }

        if (employee.getUser() == null || employee.getUser().getStatus() != UserStatus.ACTIVE) {
            throw new ForbiddenException("Assigned employee user must be ACTIVE");
        }

        return employee;
    }

    private void validateLeadStageForQuotation(Lead lead) {
        if (lead.getStage() != LeadStage.QUALIFIED && lead.getStage() != LeadStage.NEGOTIATION) {
            throw new ForbiddenException("Quotation can only be created for leads in QUALIFIED or NEGOTIATION stage");
        }
    }

    private void assertNotTerminal(Quotation quotation) {
        if (isTerminal(quotation.getStatus())) {
            throw new ForbiddenException("Quotation is in terminal stage and cannot be modified");
        }
    }

    private void assertNotConverted(Quotation quotation) {
        if (quotation.getStatus() == QuotationStatus.CONVERTED_TO_BOOKING) {
            throw new ForbiddenException("Quotation has been converted to booking and cannot be modified");
        }
    }

    private boolean isTerminal(QuotationStatus status) {
        return status == QuotationStatus.REJECTED || status == QuotationStatus.EXPIRED || status == QuotationStatus.CONVERTED_TO_BOOKING;
    }

    private BigDecimal calculateFinalAmount(BigDecimal totalAmount, BigDecimal discountAmount, BigDecimal taxPercentage) {
        if (totalAmount == null) {
            return null;
        }

        BigDecimal result = totalAmount;

        if (discountAmount != null && discountAmount.signum() > 0) {
            result = result.subtract(discountAmount);
        }

        if (taxPercentage != null && taxPercentage.signum() > 0) {
            BigDecimal taxAmount = result
                    .multiply(taxPercentage)
                    .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
            result = result.add(taxAmount);
        }

        return result;
    }

    private Quotation findActiveQuotation(Long quotationId) {
        return quotationRepository.findByIdAndDeletedAtIsNull(quotationId)
                .orElseThrow(() -> new ResourceNotFoundException("Quotation", quotationId));
    }

    private Lead findActiveLead(Long leadId) {
        return leadRepository.findByIdAndDeletedAtIsNull(leadId)
                .orElseThrow(() -> new ResourceNotFoundException("Lead", leadId));
    }

    private Customer findActiveCustomer(Long customerId) {
        return customerRepository.findByIdAndDeletedAtIsNull(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", customerId));
    }

    private Employee findActiveEmployeeByUser(Long userId) {
        return employeeRepository.findByUserIdAndDeletedAtIsNull(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee profile not found for user id " + userId));
    }

    private User requireAuthenticatedUser() {
        User actor = requestContextUtil.getCurrentUser();
        if (actor == null) {
            throw new ForbiddenException("Authentication required");
        }
        return actor;
    }

    private void requirePermission(String roleName, String action) {
        if (!permissionService.hasPermission(roleName, MODULE_QUOTATION, action)) {
            throw new ForbiddenException("Permission denied for action " + action + " on module QUOTATION");
        }
    }

    private QuotationFilterRequest copyFilter(QuotationFilterRequest request) {
        QuotationFilterRequest copy = new QuotationFilterRequest();
        if (request == null) {
            return copy;
        }

        copy.setPage(request.getPage());
        copy.setSize(request.getSize());
        copy.setSortField(request.getSortField());
        copy.setSortDirection(request.getSortDirection());
        copy.setDealerId(request.getDealerId());
        copy.setLeadId(request.getLeadId());
        copy.setCustomerId(request.getCustomerId());
        copy.setAssignedEmployeeId(request.getAssignedEmployeeId());
        copy.setStatus(request.getStatus());
        copy.setValidUntilBefore(request.getValidUntilBefore());
        copy.setValidUntilAfter(request.getValidUntilAfter());
        copy.setKeyword(request.getKeyword());
        return copy;
    }

    private String normalizeRole(String roleName) {
        return roleName == null ? "" : roleName.trim().toUpperCase();
    }

    private String normalizeCode(String code) {
        if (code == null || code.isBlank()) {
            return null;
        }
        return code.trim().toUpperCase();
    }
}

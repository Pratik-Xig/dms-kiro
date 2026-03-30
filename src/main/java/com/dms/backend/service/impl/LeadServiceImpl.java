package com.dms.backend.service.impl;

import com.dms.backend.dto.AssignLeadRequest;
import com.dms.backend.dto.ChangeLeadStageRequest;
import com.dms.backend.dto.CreateLeadRequest;
import com.dms.backend.dto.LeadFilterRequest;
import com.dms.backend.dto.LeadResponse;
import com.dms.backend.dto.PagedResponse;
import com.dms.backend.dto.UpdateLeadRequest;
import com.dms.backend.entity.Customer;
import com.dms.backend.entity.Employee;
import com.dms.backend.entity.Lead;
import com.dms.backend.entity.User;
import com.dms.backend.enums.AuditAction;
import com.dms.backend.enums.LeadSortField;
import com.dms.backend.enums.LeadStage;
import com.dms.backend.enums.UserStatus;
import com.dms.backend.exception.DuplicateResourceException;
import com.dms.backend.exception.ForbiddenException;
import com.dms.backend.exception.ResourceNotFoundException;
import com.dms.backend.mapper.LeadMapper;
import com.dms.backend.repository.CustomerRepository;
import com.dms.backend.repository.EmployeeRepository;
import com.dms.backend.repository.LeadPredicateBuilder;
import com.dms.backend.repository.LeadRepository;
import com.dms.backend.service.AuditLogService;
import com.dms.backend.service.LeadService;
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
 * Lead-domain service implementation.
 */
@Service
@RequiredArgsConstructor
public class LeadServiceImpl implements LeadService {

    private static final String MODULE_LEAD = "LEAD";

    private static final String ACTION_CREATE = "CREATE";
    private static final String ACTION_READ = "READ";
    private static final String ACTION_UPDATE = "UPDATE";
    private static final String ACTION_ASSIGN = "ASSIGN";
    private static final String ACTION_DELETE = "DELETE";

    private static final String ROLE_ADMIN = "ADMIN";
    private static final String ROLE_DEALER = "DEALER";
    private static final String ROLE_EMPLOYEE = "EMPLOYEE";

    private final LeadRepository leadRepository;
    private final CustomerRepository customerRepository;
    private final EmployeeRepository employeeRepository;
    private final LeadMapper leadMapper;
    private final LeadPredicateBuilder leadPredicateBuilder;
    private final PermissionService permissionService;
    private final RequestContextUtil requestContextUtil;
    private final AuditLogService auditLogService;

    @Override
    @Transactional
    public LeadResponse createLead(CreateLeadRequest request) {
        User actor = requireAuthenticatedUser();
        String actorRole = normalizeRole(actor.getRole().getName());
        requirePermission(actorRole, ACTION_CREATE);

        Customer customer = findActiveCustomer(request.getCustomerId());
        Long customerDealerId = customer.getDealer() != null ? customer.getDealer().getId() : null;
        if (customerDealerId == null) {
            throw new ForbiddenException("Customer dealer context missing");
        }

        if (request.getDealerId() != null && !request.getDealerId().equals(customerDealerId)) {
            throw new ForbiddenException("Lead dealerId must match customer dealer");
        }

        enforceDealerScopeForActor(actor, actorRole, customerDealerId);

        Employee assignee = resolveCreateAssignee(actor, actorRole, customerDealerId, request.getAssignedEmployeeId());

        String leadCode = normalizeCode(request.getLeadCode());
        if (leadCode != null && leadRepository.existsByDealerIdAndLeadCodeAndDeletedAtIsNull(customerDealerId, leadCode)) {
            throw new DuplicateResourceException("Active lead with this leadCode already exists in dealer scope");
        }

        Lead lead = leadMapper.toEntity(request);
        lead.setDealer(customer.getDealer());
        lead.setCustomer(customer);
        lead.setAssignedEmployee(assignee);
        lead.setLeadCode(leadCode);
        lead.setStage(LeadStage.NEW);

        Lead saved = leadRepository.save(lead);

        auditLogService.log(actor.getId(), AuditAction.LEAD_CREATED,
                "LEAD", saved.getId(), null,
                "operation=create; customerId=" + customer.getId() + "; assignedEmployeeId="
                        + (saved.getAssignedEmployee() != null ? saved.getAssignedEmployee().getId() : null)
                        + "; stage=" + saved.getStage(),
                null);

        return leadMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public LeadResponse updateLead(Long leadId, UpdateLeadRequest request) {
        User actor = requireAuthenticatedUser();
        String actorRole = normalizeRole(actor.getRole().getName());
        requirePermission(actorRole, ACTION_UPDATE);

        Lead lead = findActiveLead(leadId);
        enforceLeadAccess(actor, actorRole, lead, true);
        assertNotTerminal(lead);

        String oldValue = "title=" + lead.getTitle() + "; priority=" + lead.getPriority() + "; source=" + lead.getSource();

        leadMapper.updateEntity(request, lead);
        Lead saved = leadRepository.save(lead);

        auditLogService.log(actor.getId(), AuditAction.LEAD_UPDATED,
                "LEAD", saved.getId(), oldValue,
                "operation=update; title=" + saved.getTitle() + "; priority=" + saved.getPriority() + "; source=" + saved.getSource(),
                null);

        return leadMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public LeadResponse assignLead(Long leadId, AssignLeadRequest request) {
        User actor = requireAuthenticatedUser();
        String actorRole = normalizeRole(actor.getRole().getName());
        requirePermission(actorRole, ACTION_ASSIGN);

        if (ROLE_EMPLOYEE.equals(actorRole)) {
            throw new ForbiddenException("EMPLOYEE cannot reassign leads");
        }

        Lead lead = findActiveLead(leadId);
        enforceLeadAccess(actor, actorRole, lead, false);
        assertNotTerminal(lead);

        Long dealerId = lead.getDealer() != null ? lead.getDealer().getId() : null;
        if (dealerId == null) {
            throw new ForbiddenException("Lead dealer context missing");
        }

        Employee assignee = validateAssignee(request.getAssignedEmployeeId(), dealerId);
        Long oldAssigneeId = lead.getAssignedEmployee() != null ? lead.getAssignedEmployee().getId() : null;

        lead.setAssignedEmployee(assignee);
        Lead saved = leadRepository.save(lead);

        auditLogService.log(actor.getId(), AuditAction.LEAD_ASSIGNED,
                "LEAD", saved.getId(),
                "assignedEmployeeId=" + oldAssigneeId,
                "assignedEmployeeId=" + assignee.getId(),
                null);

        return leadMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public LeadResponse changeLeadStage(Long leadId, ChangeLeadStageRequest request) {
        User actor = requireAuthenticatedUser();
        String actorRole = normalizeRole(actor.getRole().getName());
        requirePermission(actorRole, ACTION_UPDATE);

        Lead lead = findActiveLead(leadId);
        enforceLeadAccess(actor, actorRole, lead, true);
        assertNotTerminal(lead);

        LeadStage oldStage = lead.getStage();
        lead.setStage(request.getStage());
        if (request.getStage() != LeadStage.NEW) {
            lead.setLastContactAt(LocalDateTime.now());
        }
        if (isTerminal(request.getStage())) {
            lead.setNextFollowUpAt(null);
        }

        Lead saved = leadRepository.save(lead);

        auditLogService.log(actor.getId(), AuditAction.LEAD_STAGE_CHANGED,
                "LEAD", saved.getId(),
                "stage=" + oldStage,
                "stage=" + saved.getStage(),
                null);

        return leadMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public LeadResponse findLeadById(Long leadId) {
        User actor = requireAuthenticatedUser();
        String actorRole = normalizeRole(actor.getRole().getName());
        requirePermission(actorRole, ACTION_READ);

        Lead lead = findActiveLead(leadId);
        enforceLeadAccess(actor, actorRole, lead, false);

        return leadMapper.toResponse(lead);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<LeadResponse> searchLeads(LeadFilterRequest request) {
        User actor = requireAuthenticatedUser();
        String actorRole = normalizeRole(actor.getRole().getName());
        requirePermission(actorRole, ACTION_READ);

        LeadFilterRequest effective = copyFilter(request);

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
            effective.setAssignedEmployeeId(actorEmployee.getId());
        }

        Pageable pageable = PaginationUtil.toPageable(effective, LeadSortField.allowedValues());
        Page<Lead> page = leadRepository.findAll(leadPredicateBuilder.build(effective), pageable);
        Page<LeadResponse> mapped = page.map(leadMapper::toResponse);

        return PaginationUtil.toPagedResponse(mapped);
    }

    @Override
    @Transactional
    public void softDeleteLead(Long leadId) {
        User actor = requireAuthenticatedUser();
        String actorRole = normalizeRole(actor.getRole().getName());
        requirePermission(actorRole, ACTION_DELETE);

        if (ROLE_EMPLOYEE.equals(actorRole)) {
            throw new ForbiddenException("EMPLOYEE cannot soft-delete leads");
        }

        Lead lead = findActiveLead(leadId);
        enforceLeadAccess(actor, actorRole, lead, false);

        lead.setDeletedAt(LocalDateTime.now());
        leadRepository.save(lead);

        auditLogService.log(actor.getId(), AuditAction.LEAD_SOFT_DELETED,
                "LEAD", lead.getId(),
                "deletedAt=null",
                "operation=soft-delete; deletedAt=" + lead.getDeletedAt(),
                null);
    }

    private void enforceLeadAccess(User actor, String actorRole, Lead lead, boolean employeeWriteCheck) {
        if (ROLE_ADMIN.equals(actorRole)) {
            return;
        }

        Long actorDealerId = actor.getDealer() != null ? actor.getDealer().getId() : null;
        Long leadDealerId = lead.getDealer() != null ? lead.getDealer().getId() : null;
        if (actorDealerId == null || leadDealerId == null || !actorDealerId.equals(leadDealerId)) {
            throw new ForbiddenException("Cross-dealer access is not allowed");
        }

        if (ROLE_DEALER.equals(actorRole)) {
            return;
        }

        if (ROLE_EMPLOYEE.equals(actorRole)) {
            Employee actorEmployee = findActiveEmployeeByUser(actor.getId());
            Long assignedEmployeeId = lead.getAssignedEmployee() != null ? lead.getAssignedEmployee().getId() : null;

            if (assignedEmployeeId == null || !assignedEmployeeId.equals(actorEmployee.getId())) {
                throw new ForbiddenException("EMPLOYEE can access only leads assigned to self");
            }

            if (employeeWriteCheck && !assignedEmployeeId.equals(actorEmployee.getId())) {
                throw new ForbiddenException("EMPLOYEE can modify only leads assigned to self");
            }
            return;
        }

        throw new ForbiddenException("Role is not allowed for lead operations");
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
                throw new ForbiddenException("EMPLOYEE can only assign lead to self during create");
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

    private void assertNotTerminal(Lead lead) {
        if (isTerminal(lead.getStage())) {
            throw new ForbiddenException("Lead is in terminal stage and cannot be modified");
        }
    }

    private boolean isTerminal(LeadStage stage) {
        return stage == LeadStage.WON || stage == LeadStage.LOST || stage == LeadStage.DROPPED;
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
        if (!permissionService.hasPermission(roleName, MODULE_LEAD, action)) {
            throw new ForbiddenException("Permission denied for action " + action + " on module LEAD");
        }
    }

    private LeadFilterRequest copyFilter(LeadFilterRequest request) {
        LeadFilterRequest copy = new LeadFilterRequest();
        if (request == null) {
            return copy;
        }

        copy.setPage(request.getPage());
        copy.setSize(request.getSize());
        copy.setSortField(request.getSortField());
        copy.setSortDirection(request.getSortDirection());
        copy.setDealerId(request.getDealerId());
        copy.setCustomerId(request.getCustomerId());
        copy.setAssignedEmployeeId(request.getAssignedEmployeeId());
        copy.setStage(request.getStage());
        copy.setSource(request.getSource());
        copy.setPriority(request.getPriority());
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

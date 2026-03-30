package com.dms.backend.service.impl;

import com.dms.backend.dto.AssignCustomerRequest;
import com.dms.backend.dto.CreateCustomerRequest;
import com.dms.backend.dto.CustomerFilterRequest;
import com.dms.backend.dto.CustomerResponse;
import com.dms.backend.dto.PagedResponse;
import com.dms.backend.dto.UpdateCustomerRequest;
import com.dms.backend.entity.Customer;
import com.dms.backend.entity.Dealer;
import com.dms.backend.entity.Employee;
import com.dms.backend.entity.User;
import com.dms.backend.enums.AuditAction;
import com.dms.backend.enums.CustomerSortField;
import com.dms.backend.enums.UserStatus;
import com.dms.backend.exception.DuplicateResourceException;
import com.dms.backend.exception.ForbiddenException;
import com.dms.backend.exception.ResourceNotFoundException;
import com.dms.backend.mapper.CustomerMapper;
import com.dms.backend.repository.CustomerPredicateBuilder;
import com.dms.backend.repository.CustomerRepository;
import com.dms.backend.repository.DealerRepository;
import com.dms.backend.repository.EmployeeRepository;
import com.dms.backend.service.AuditLogService;
import com.dms.backend.service.CustomerService;
import com.dms.backend.service.PermissionService;
import com.dms.backend.util.PaginationUtil;
import com.dms.backend.util.RequestContextUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Customer-domain service implementation.
 */
@Service
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService {

    private static final String MODULE_CUSTOMER = "CUSTOMER";

    private static final String ACTION_CREATE = "CREATE";
    private static final String ACTION_READ = "READ";
    private static final String ACTION_UPDATE = "UPDATE";
    private static final String ACTION_ASSIGN = "ASSIGN";
    private static final String ACTION_DELETE = "DELETE";

    private static final String ROLE_ADMIN = "ADMIN";
    private static final String ROLE_DEALER = "DEALER";
    private static final String ROLE_EMPLOYEE = "EMPLOYEE";

    private final CustomerRepository customerRepository;
    private final DealerRepository dealerRepository;
    private final EmployeeRepository employeeRepository;
    private final CustomerMapper customerMapper;
    private final CustomerPredicateBuilder customerPredicateBuilder;
    private final PermissionService permissionService;
    private final RequestContextUtil requestContextUtil;
    private final AuditLogService auditLogService;

    @Override
    @Transactional
    public CustomerResponse createCustomer(CreateCustomerRequest request) {
        User actor = requireAuthenticatedUser();
        String actorRole = normalizeRole(actor.getRole().getName());
        requirePermission(actorRole, ACTION_CREATE);

        Long dealerId = resolveCreateDealerId(actor, actorRole, request.getDealerId());
        Dealer dealer = findActiveDealer(dealerId);

        String normalizedMobile = normalizeMobile(request.getMobileNumber());
        if (customerRepository.existsByDealerIdAndMobileNumberAndDeletedAtIsNull(dealerId, normalizedMobile)) {
            throw new DuplicateResourceException("Active customer with this mobile number already exists in dealer scope");
        }

        String normalizedCode = normalizeCode(request.getCustomerCode());
        if (normalizedCode != null
                && customerRepository.existsByDealerIdAndCustomerCodeAndDeletedAtIsNull(dealerId, normalizedCode)) {
            throw new DuplicateResourceException("Active customer with this customerCode already exists in dealer scope");
        }

        Employee assignee = resolveCreateAssignee(actor, actorRole, dealerId, request.getAssignedEmployeeId());

        Customer customer = customerMapper.toEntity(request);
        customer.setDealer(dealer);
        customer.setAssignedEmployee(assignee);
        customer.setMobileNumber(normalizedMobile);
        customer.setCustomerCode(normalizedCode);

        Customer saved = customerRepository.save(customer);

        auditLogService.log(actor.getId(), AuditAction.CUSTOMER_CREATED,
                "CUSTOMER", saved.getId(), null,
                "operation=create; mobile=" + saved.getMobileNumber() + "; dealerId=" + dealerId
                        + "; assignedEmployeeId=" + (saved.getAssignedEmployee() != null ? saved.getAssignedEmployee().getId() : null),
                null);

        return customerMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public CustomerResponse updateCustomer(Long customerId, UpdateCustomerRequest request) {
        User actor = requireAuthenticatedUser();
        String actorRole = normalizeRole(actor.getRole().getName());
        requirePermission(actorRole, ACTION_UPDATE);

        Customer target = findActiveCustomer(customerId);
        enforceCustomerAccess(actor, actorRole, target, true);

        String oldValue = "fullName=" + target.getFullName() + "; mobile=" + target.getMobileNumber();

        customerMapper.updateEntity(request, target);

        if (request.getMobileNumber() != null) {
            String normalizedMobile = normalizeMobile(request.getMobileNumber());
            if (customerRepository.existsByDealerIdAndMobileNumberAndDeletedAtIsNullAndIdNot(
                    target.getDealer().getId(), normalizedMobile, target.getId())) {
                throw new DuplicateResourceException("Active customer with this mobile number already exists in dealer scope");
            }
            target.setMobileNumber(normalizedMobile);
        }

        Customer saved = customerRepository.save(target);

        auditLogService.log(actor.getId(), AuditAction.CUSTOMER_UPDATED,
                "CUSTOMER", saved.getId(), oldValue,
                "operation=update; fullName=" + saved.getFullName() + "; mobile=" + saved.getMobileNumber(),
                null);

        return customerMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public CustomerResponse assignCustomer(Long customerId, AssignCustomerRequest request) {
        User actor = requireAuthenticatedUser();
        String actorRole = normalizeRole(actor.getRole().getName());
        requirePermission(actorRole, ACTION_ASSIGN);

        if (ROLE_EMPLOYEE.equals(actorRole)) {
            throw new ForbiddenException("EMPLOYEE cannot reassign customers");
        }

        Customer target = findActiveCustomer(customerId);
        enforceCustomerAccess(actor, actorRole, target, false);

        Employee assignee = validateAssignee(request.getAssignedEmployeeId(), target.getDealer().getId());
        Long oldAssigneeId = target.getAssignedEmployee() != null ? target.getAssignedEmployee().getId() : null;

        target.setAssignedEmployee(assignee);
        Customer saved = customerRepository.save(target);

        auditLogService.log(actor.getId(), AuditAction.CUSTOMER_UPDATED,
                "CUSTOMER", saved.getId(),
                "assignedEmployeeId=" + oldAssigneeId,
                "operation=assign; assignedEmployeeId=" + assignee.getId(),
                null);

        return customerMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerResponse findCustomerById(Long customerId) {
        User actor = requireAuthenticatedUser();
        String actorRole = normalizeRole(actor.getRole().getName());
        requirePermission(actorRole, ACTION_READ);

        Customer target = findActiveCustomer(customerId);
        enforceCustomerAccess(actor, actorRole, target, false);

        return customerMapper.toResponse(target);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<CustomerResponse> searchCustomers(CustomerFilterRequest request) {
        User actor = requireAuthenticatedUser();
        String actorRole = normalizeRole(actor.getRole().getName());
        requirePermission(actorRole, ACTION_READ);

        CustomerFilterRequest effective = copyFilter(request);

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

        Pageable pageable = PaginationUtil.toPageable(effective, CustomerSortField.allowedValues());
        Page<Customer> page = customerRepository.findAll(customerPredicateBuilder.build(effective), pageable);
        Page<CustomerResponse> mapped = page.map(customerMapper::toResponse);

        return PaginationUtil.toPagedResponse(mapped);
    }

    @Override
    @Transactional
    public void softDeleteCustomer(Long customerId) {
        User actor = requireAuthenticatedUser();
        String actorRole = normalizeRole(actor.getRole().getName());
        requirePermission(actorRole, ACTION_DELETE);

        if (ROLE_EMPLOYEE.equals(actorRole)) {
            throw new ForbiddenException("EMPLOYEE cannot soft-delete customers");
        }

        Customer target = findActiveCustomer(customerId);
        enforceCustomerAccess(actor, actorRole, target, false);

        target.setDeletedAt(java.time.LocalDateTime.now());
        customerRepository.save(target);

        auditLogService.log(actor.getId(), AuditAction.CUSTOMER_UPDATED,
                "CUSTOMER", target.getId(),
                "deletedAt=null",
                "operation=soft-delete; deletedAt=" + target.getDeletedAt(),
                null);
    }

    private Long resolveCreateDealerId(User actor, String actorRole, Long requestedDealerId) {
        if (ROLE_ADMIN.equals(actorRole)) {
            if (requestedDealerId == null) {
                throw new ForbiddenException("ADMIN must provide dealerId for customer creation");
            }
            return requestedDealerId;
        }

        Long actorDealerId = actor.getDealer() != null ? actor.getDealer().getId() : null;
        if (actorDealerId == null) {
            throw new ForbiddenException("Dealer context missing");
        }

        if (requestedDealerId != null && !requestedDealerId.equals(actorDealerId)) {
            throw new ForbiddenException("Cannot create customer outside own dealer scope");
        }

        return actorDealerId;
    }

    private Employee resolveCreateAssignee(User actor, String actorRole, Long dealerId, Long requestedAssigneeId) {
        if (ROLE_EMPLOYEE.equals(actorRole)) {
            Employee actorEmployee = findActiveEmployeeByUser(actor.getId());
            if (!actorEmployee.getDealer().getId().equals(dealerId)) {
                throw new ForbiddenException("Employee dealer scope mismatch");
            }
            if (requestedAssigneeId != null && !requestedAssigneeId.equals(actorEmployee.getId())) {
                throw new ForbiddenException("EMPLOYEE cannot assign customer to another employee");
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

    private void enforceCustomerAccess(User actor, String actorRole, Customer customer, boolean employeeMustBeAssigneeForWrite) {
        if (ROLE_ADMIN.equals(actorRole)) {
            return;
        }

        Long actorDealerId = actor.getDealer() != null ? actor.getDealer().getId() : null;
        Long customerDealerId = customer.getDealer() != null ? customer.getDealer().getId() : null;

        if (actorDealerId == null || customerDealerId == null || !actorDealerId.equals(customerDealerId)) {
            throw new ForbiddenException("Cross-dealer access is not allowed");
        }

        if (ROLE_DEALER.equals(actorRole)) {
            return;
        }

        if (ROLE_EMPLOYEE.equals(actorRole)) {
            Employee actorEmployee = findActiveEmployeeByUser(actor.getId());
            Long assignedEmployeeId = customer.getAssignedEmployee() != null ? customer.getAssignedEmployee().getId() : null;

            if (assignedEmployeeId == null || !assignedEmployeeId.equals(actorEmployee.getId())) {
                throw new ForbiddenException("EMPLOYEE can access only customers assigned to self");
            }

            if (employeeMustBeAssigneeForWrite && !assignedEmployeeId.equals(actorEmployee.getId())) {
                throw new ForbiddenException("EMPLOYEE can update only customers assigned to self");
            }

            return;
        }

        throw new ForbiddenException("Role is not allowed for customer operations");
    }

    private Customer findActiveCustomer(Long customerId) {
        return customerRepository.findByIdAndDeletedAtIsNull(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", customerId));
    }

    private Dealer findActiveDealer(Long dealerId) {
        return dealerRepository.findByIdAndDeletedAtIsNull(dealerId)
                .orElseThrow(() -> new ResourceNotFoundException("Dealer", dealerId));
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
        if (!permissionService.hasPermission(roleName, MODULE_CUSTOMER, action)) {
            throw new ForbiddenException("Permission denied for action " + action + " on module CUSTOMER");
        }
    }

    private String normalizeRole(String roleName) {
        return roleName == null ? "" : roleName.trim().toUpperCase();
    }

    private String normalizeMobile(String mobileNumber) {
        return mobileNumber == null ? null : mobileNumber.trim();
    }

    private String normalizeCode(String code) {
        if (code == null || code.isBlank()) {
            return null;
        }
        return code.trim().toUpperCase();
    }

    private CustomerFilterRequest copyFilter(CustomerFilterRequest request) {
        CustomerFilterRequest copy = new CustomerFilterRequest();
        if (request == null) {
            return copy;
        }

        copy.setPage(request.getPage());
        copy.setSize(request.getSize());
        copy.setSortField(request.getSortField());
        copy.setSortDirection(request.getSortDirection());
        copy.setDealerId(request.getDealerId());
        copy.setAssignedEmployeeId(request.getAssignedEmployeeId());
        copy.setSource(request.getSource());
        copy.setKeyword(request.getKeyword());
        return copy;
    }
}

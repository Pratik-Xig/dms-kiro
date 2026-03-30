package com.dms.backend.service.impl;

import com.dms.backend.dto.BookingFilterRequest;
import com.dms.backend.dto.BookingResponse;
import com.dms.backend.dto.ChangeBookingStatusRequest;
import com.dms.backend.dto.CreateBookingRequest;
import com.dms.backend.dto.PagedResponse;
import com.dms.backend.dto.UpdateBookingRequest;
import com.dms.backend.entity.Booking;
import com.dms.backend.entity.Customer;
import com.dms.backend.entity.Employee;
import com.dms.backend.entity.Lead;
import com.dms.backend.entity.Quotation;
import com.dms.backend.entity.User;
import com.dms.backend.enums.AuditAction;
import com.dms.backend.enums.BookingSortField;
import com.dms.backend.enums.BookingStatus;
import com.dms.backend.enums.QuotationStatus;
import com.dms.backend.enums.UserStatus;
import com.dms.backend.exception.BusinessRuleException;
import com.dms.backend.exception.DuplicateResourceException;
import com.dms.backend.exception.ForbiddenException;
import com.dms.backend.exception.ResourceNotFoundException;
import com.dms.backend.mapper.BookingMapper;
import com.dms.backend.repository.BookingPredicateBuilder;
import com.dms.backend.repository.BookingRepository;
import com.dms.backend.repository.CustomerRepository;
import com.dms.backend.repository.EmployeeRepository;
import com.dms.backend.repository.LeadRepository;
import com.dms.backend.repository.QuotationRepository;
import com.dms.backend.service.AuditLogService;
import com.dms.backend.service.BookingService;
import com.dms.backend.service.PermissionService;
import com.dms.backend.util.PaginationUtil;
import com.dms.backend.util.RequestContextUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Booking-domain service implementation.
 *
 * <p>Locked design constraints:
 * <ul>
 *   <li>Booking must always belong to quotation, lead and customer</li>
 *   <li>Dealer must match quotation.dealer, lead.dealer and customer.dealer</li>
 *   <li>Only one booking may exist per quotation</li>
 *   <li>Create allowed only from ACCEPTED quotation</li>
 *   <li>On create, quotation becomes CONVERTED_TO_BOOKING</li>
 *   <li>EMPLOYEE create/read/update only for self-assigned leads</li>
 *   <li>EMPLOYEE cannot reassign bookings</li>
 *   <li>Soft delete only</li>
 * </ul>
 */
@Service
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService {

    private static final String MODULE_BOOKING = "BOOKING";

    private static final String ACTION_CREATE = "CREATE";
    private static final String ACTION_READ = "READ";
    private static final String ACTION_UPDATE = "UPDATE";
    private static final String ACTION_DELETE = "DELETE";

    private static final String ROLE_ADMIN = "ADMIN";
    private static final String ROLE_DEALER = "DEALER";
    private static final String ROLE_EMPLOYEE = "EMPLOYEE";

    private final BookingRepository bookingRepository;
    private final QuotationRepository quotationRepository;
    private final LeadRepository leadRepository;
    private final CustomerRepository customerRepository;
    private final EmployeeRepository employeeRepository;
    private final BookingMapper bookingMapper;
    private final BookingPredicateBuilder bookingPredicateBuilder;
    private final PermissionService permissionService;
    private final RequestContextUtil requestContextUtil;
    private final AuditLogService auditLogService;

    @Override
    @Transactional
    public BookingResponse createBooking(CreateBookingRequest request) {
        User actor = requireAuthenticatedUser();
        String actorRole = normalizeRole(actor.getRole().getName());
        requirePermission(actorRole, ACTION_CREATE);

        Quotation quotation = findActiveQuotation(request.getQuotationId());
        if (quotation.getStatus() != QuotationStatus.ACCEPTED) {
            throw new ForbiddenException("Booking can be created only from ACCEPTED quotation");
        }

        if (bookingRepository.existsByQuotationIdAndDeletedAtIsNull(quotation.getId())) {
            throw new DuplicateResourceException("Booking already exists for this quotation");
        }

        Lead lead = findActiveLead(request.getLeadId());
        Customer customer = findActiveCustomer(request.getCustomerId());

        validateQuotationLeadCustomerConsistency(quotation, lead, customer);

        Long dealerId = validateDealerConsistency(quotation, lead, customer);
        if (request.getDealerId() != null && !request.getDealerId().equals(dealerId)) {
            throw new ForbiddenException("Booking dealerId must match quotation/lead/customer dealer");
        }

        enforceDealerScopeForActor(actor, actorRole, dealerId);

        Employee assignee = resolveCreateAssignee(actor, actorRole, dealerId, lead, request.getAssignedEmployeeId());

        String bookingCode = normalizeCode(request.getBookingCode());
        if (bookingCode != null && bookingRepository.existsByDealerIdAndBookingCodeAndDeletedAtIsNull(dealerId, bookingCode)) {
            throw new DuplicateResourceException("Active booking with this bookingCode already exists in dealer scope");
        }

        BigDecimal bookingAmount = resolveBookingAmount(quotation);
        BigDecimal advanceAmount = request.getAdvanceAmount() == null ? BigDecimal.ZERO : request.getAdvanceAmount();
        validateAdvanceAmount(advanceAmount, bookingAmount);
        BigDecimal balanceAmount = bookingAmount.subtract(advanceAmount);

        Booking booking = bookingMapper.toEntity(request);
        booking.setQuotation(quotation);
        booking.setLead(lead);
        booking.setCustomer(customer);
        booking.setDealer(quotation.getDealer());
        booking.setAssignedEmployee(assignee != null ? assignee : lead.getAssignedEmployee());
        booking.setBookingCode(bookingCode);
        booking.setBookingDate(request.getBookingDate() != null ? request.getBookingDate() : LocalDateTime.now());
        booking.setStatus(BookingStatus.DRAFT);
        booking.setBookingAmount(bookingAmount);
        booking.setAdvanceAmount(advanceAmount);
        booking.setBalanceAmount(balanceAmount);

        Booking saved = bookingRepository.save(booking);

        quotation.setStatus(QuotationStatus.CONVERTED_TO_BOOKING);
        quotation.setVersion(quotation.getVersion() + 1);
        quotationRepository.save(quotation);

        auditLogService.log(actor.getId(), AuditAction.BOOKING_CREATED,
                "BOOKING", saved.getId(), null,
                "operation=create; quotationId=" + quotation.getId()
                        + "; leadId=" + lead.getId()
                        + "; customerId=" + customer.getId()
                        + "; status=" + saved.getStatus()
                        + "; bookingAmount=" + saved.getBookingAmount()
                        + "; advanceAmount=" + saved.getAdvanceAmount()
                        + "; balanceAmount=" + saved.getBalanceAmount(),
                null);

        return bookingMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public BookingResponse updateBooking(Long bookingId, UpdateBookingRequest request) {
        User actor = requireAuthenticatedUser();
        String actorRole = normalizeRole(actor.getRole().getName());
        requirePermission(actorRole, ACTION_UPDATE);

        Booking booking = findActiveBooking(bookingId);
        enforceBookingAccess(actor, actorRole, booking, true);
        assertNotTerminal(booking);

        String oldValue = "assignedEmployeeId=" + (booking.getAssignedEmployee() != null ? booking.getAssignedEmployee().getId() : null)
                + "; advanceAmount=" + booking.getAdvanceAmount()
                + "; balanceAmount=" + booking.getBalanceAmount()
                + "; expectedDeliveryDate=" + booking.getExpectedDeliveryDate();

        if (ROLE_EMPLOYEE.equals(actorRole) && request.getAssignedEmployeeId() != null) {
            throw new ForbiddenException("EMPLOYEE cannot reassign bookings");
        }

        bookingMapper.updateEntity(request, booking);

        if (!ROLE_EMPLOYEE.equals(actorRole) && request.getAssignedEmployeeId() != null) {
            Employee assignee = validateAssignee(request.getAssignedEmployeeId(), booking.getDealer().getId());
            booking.setAssignedEmployee(assignee);
        }

        BigDecimal advanceAmount = booking.getAdvanceAmount() == null ? BigDecimal.ZERO : booking.getAdvanceAmount();
        validateAdvanceAmount(advanceAmount, booking.getBookingAmount());
        booking.setAdvanceAmount(advanceAmount);
        booking.setBalanceAmount(booking.getBookingAmount().subtract(advanceAmount));

        Booking saved = bookingRepository.save(booking);

        auditLogService.log(actor.getId(), AuditAction.BOOKING_UPDATED,
                "BOOKING", saved.getId(), oldValue,
                "operation=update; assignedEmployeeId=" + (saved.getAssignedEmployee() != null ? saved.getAssignedEmployee().getId() : null)
                        + "; advanceAmount=" + saved.getAdvanceAmount()
                        + "; balanceAmount=" + saved.getBalanceAmount()
                        + "; expectedDeliveryDate=" + saved.getExpectedDeliveryDate(),
                null);

        return bookingMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public BookingResponse changeBookingStatus(Long bookingId, ChangeBookingStatusRequest request) {
        User actor = requireAuthenticatedUser();
        String actorRole = normalizeRole(actor.getRole().getName());
        requirePermission(actorRole, ACTION_UPDATE);

        Booking booking = findActiveBooking(bookingId);
        enforceBookingAccess(actor, actorRole, booking, true);
        assertNotTerminal(booking);

        BookingStatus targetStatus = request.getStatus();
        validateStatusTransition(booking.getStatus(), targetStatus);

        BookingStatus oldStatus = booking.getStatus();
        booking.setStatus(targetStatus);

        Booking saved = bookingRepository.save(booking);

        AuditAction action = resolveStatusAuditAction(targetStatus);
        auditLogService.log(actor.getId(), action,
                "BOOKING", saved.getId(),
                "status=" + oldStatus,
                "status=" + saved.getStatus(),
                null);

        return bookingMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public BookingResponse findBookingById(Long bookingId) {
        User actor = requireAuthenticatedUser();
        String actorRole = normalizeRole(actor.getRole().getName());
        requirePermission(actorRole, ACTION_READ);

        Booking booking = findActiveBooking(bookingId);
        enforceBookingAccess(actor, actorRole, booking, false);

        return bookingMapper.toResponse(booking);
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<BookingResponse> searchBookings(BookingFilterRequest request) {
        User actor = requireAuthenticatedUser();
        String actorRole = normalizeRole(actor.getRole().getName());
        requirePermission(actorRole, ACTION_READ);

        BookingFilterRequest effective = copyFilter(request);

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

        Pageable pageable = PaginationUtil.toPageable(effective, BookingSortField.allowedValues());
        Page<Booking> page = bookingRepository.findAll(bookingPredicateBuilder.build(effective), pageable);
        Page<BookingResponse> mapped = page.map(bookingMapper::toResponse);

        return PaginationUtil.toPagedResponse(mapped);
    }

    @Override
    @Transactional
    public void softDeleteBooking(Long bookingId) {
        User actor = requireAuthenticatedUser();
        String actorRole = normalizeRole(actor.getRole().getName());
        requirePermission(actorRole, ACTION_DELETE);

        if (ROLE_EMPLOYEE.equals(actorRole)) {
            throw new ForbiddenException("EMPLOYEE cannot soft-delete bookings");
        }

        Booking booking = findActiveBooking(bookingId);
        enforceBookingAccess(actor, actorRole, booking, false);

        booking.setDeletedAt(LocalDateTime.now());
        bookingRepository.save(booking);

        auditLogService.log(actor.getId(), AuditAction.BOOKING_SOFT_DELETED,
                "BOOKING", booking.getId(),
                "deletedAt=null",
                "operation=soft-delete; deletedAt=" + booking.getDeletedAt(),
                null);
    }

    private void enforceBookingAccess(User actor, String actorRole, Booking booking, boolean employeeWriteCheck) {
        if (ROLE_ADMIN.equals(actorRole)) {
            return;
        }

        Long actorDealerId = actor.getDealer() != null ? actor.getDealer().getId() : null;
        Long bookingDealerId = booking.getDealer() != null ? booking.getDealer().getId() : null;
        if (actorDealerId == null || bookingDealerId == null || !actorDealerId.equals(bookingDealerId)) {
            throw new ForbiddenException("Cross-dealer access is not allowed");
        }

        if (ROLE_DEALER.equals(actorRole)) {
            return;
        }

        if (ROLE_EMPLOYEE.equals(actorRole)) {
            Employee actorEmployee = findActiveEmployeeByUser(actor.getId());
            Long leadAssigneeId = booking.getLead() != null && booking.getLead().getAssignedEmployee() != null
                    ? booking.getLead().getAssignedEmployee().getId() : null;

            if (leadAssigneeId == null || !leadAssigneeId.equals(actorEmployee.getId())) {
                throw new ForbiddenException("EMPLOYEE can access only bookings linked to self-assigned leads");
            }

            if (employeeWriteCheck && isTerminal(booking.getStatus())) {
                throw new ForbiddenException("EMPLOYEE cannot modify terminal bookings");
            }
            return;
        }

        throw new ForbiddenException("Role is not allowed for booking operations");
    }

    private Employee resolveCreateAssignee(User actor, String actorRole, Long dealerId, Lead lead, Long requestedAssigneeId) {
        Long leadAssigneeId = lead.getAssignedEmployee() != null ? lead.getAssignedEmployee().getId() : null;

        if (ROLE_EMPLOYEE.equals(actorRole)) {
            Employee actorEmployee = findActiveEmployeeByUser(actor.getId());
            Long actorEmployeeDealerId = actorEmployee.getDealer() != null ? actorEmployee.getDealer().getId() : null;
            if (actorEmployeeDealerId == null || !actorEmployeeDealerId.equals(dealerId)) {
                throw new ForbiddenException("Employee dealer scope mismatch");
            }

            if (leadAssigneeId == null || !leadAssigneeId.equals(actorEmployee.getId())) {
                throw new ForbiddenException("EMPLOYEE can create bookings only for self-assigned leads/quotations");
            }

            if (requestedAssigneeId != null && !requestedAssigneeId.equals(actorEmployee.getId())) {
                throw new ForbiddenException("EMPLOYEE can only assign booking to self during create");
            }
            return actorEmployee;
        }

        if (requestedAssigneeId == null) {
            return lead.getAssignedEmployee();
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

    private void validateQuotationLeadCustomerConsistency(Quotation quotation, Lead lead, Customer customer) {
        Long quotationLeadId = quotation.getLead() != null ? quotation.getLead().getId() : null;
        Long quotationCustomerId = quotation.getCustomer() != null ? quotation.getCustomer().getId() : null;

        if (quotationLeadId == null || !quotationLeadId.equals(lead.getId())) {
            throw new ForbiddenException("Booking leadId must match quotation.leadId");
        }

        if (quotationCustomerId == null || !quotationCustomerId.equals(customer.getId())) {
            throw new ForbiddenException("Booking customerId must match quotation.customerId");
        }
    }

    private Long validateDealerConsistency(Quotation quotation, Lead lead, Customer customer) {
        Long quotationDealerId = quotation.getDealer() != null ? quotation.getDealer().getId() : null;
        Long leadDealerId = lead.getDealer() != null ? lead.getDealer().getId() : null;
        Long customerDealerId = customer.getDealer() != null ? customer.getDealer().getId() : null;

        if (quotationDealerId == null || leadDealerId == null || customerDealerId == null
                || !quotationDealerId.equals(leadDealerId)
                || !quotationDealerId.equals(customerDealerId)) {
            throw new ForbiddenException("Dealer mismatch across quotation, lead and customer");
        }

        return quotationDealerId;
    }

    private void validateAdvanceAmount(BigDecimal advanceAmount, BigDecimal bookingAmount) {
        if (bookingAmount == null) {
            throw new BusinessRuleException("Booking amount is required");
        }
        if (bookingAmount.signum() < 0) {
            throw new BusinessRuleException("Booking amount cannot be negative");
        }
        if (advanceAmount == null) {
            return;
        }
        if (advanceAmount.signum() < 0) {
            throw new BusinessRuleException("Advance amount cannot be negative");
        }
        if (advanceAmount.compareTo(bookingAmount) > 0) {
            throw new BusinessRuleException("Advance amount cannot exceed booking amount");
        }
    }

    private BigDecimal resolveBookingAmount(Quotation quotation) {
        BigDecimal bookingAmount = quotation.getFinalAmount();
        if (bookingAmount == null) {
            throw new BusinessRuleException("Quotation finalAmount is required to create booking");
        }
        if (bookingAmount.signum() < 0) {
            throw new BusinessRuleException("Quotation finalAmount cannot be negative");
        }
        return bookingAmount;
    }

    private void validateStatusTransition(BookingStatus current, BookingStatus target) {
        if (target == null) {
            throw new BusinessRuleException("Target booking status is required");
        }

        if (current == target) {
            return;
        }

        if (current == BookingStatus.DRAFT
                && (target == BookingStatus.CONFIRMED || target == BookingStatus.CANCELLED)) {
            return;
        }

        if (current == BookingStatus.CONFIRMED
                && (target == BookingStatus.COMPLETED || target == BookingStatus.CANCELLED)) {
            return;
        }

        throw new ForbiddenException("Invalid booking status transition: " + current + " -> " + target);
    }

    private AuditAction resolveStatusAuditAction(BookingStatus status) {
        if (status == BookingStatus.CONFIRMED) {
            return AuditAction.BOOKING_CONFIRMED;
        }
        if (status == BookingStatus.CANCELLED) {
            return AuditAction.BOOKING_CANCELLED;
        }
        return AuditAction.BOOKING_STATUS_CHANGED;
    }

    private void assertNotTerminal(Booking booking) {
        if (isTerminal(booking.getStatus())) {
            throw new ForbiddenException("Booking is in terminal stage and cannot be modified");
        }
    }

    private boolean isTerminal(BookingStatus status) {
        return status == BookingStatus.CANCELLED || status == BookingStatus.COMPLETED;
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

    private Booking findActiveBooking(Long bookingId) {
        return bookingRepository.findByIdAndDeletedAtIsNull(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking", bookingId));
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
        if (!permissionService.hasPermission(roleName, MODULE_BOOKING, action)) {
            throw new ForbiddenException("Permission denied for action " + action + " on module BOOKING");
        }
    }

    private BookingFilterRequest copyFilter(BookingFilterRequest request) {
        BookingFilterRequest copy = new BookingFilterRequest();
        if (request == null) {
            return copy;
        }

        copy.setPage(request.getPage());
        copy.setSize(request.getSize());
        copy.setSortField(request.getSortField());
        copy.setSortDirection(request.getSortDirection());
        copy.setDealerId(request.getDealerId());
        copy.setQuotationId(request.getQuotationId());
        copy.setLeadId(request.getLeadId());
        copy.setCustomerId(request.getCustomerId());
        copy.setAssignedEmployeeId(request.getAssignedEmployeeId());
        copy.setStatus(request.getStatus());
        copy.setBookingDateFrom(request.getBookingDateFrom());
        copy.setBookingDateTo(request.getBookingDateTo());
        copy.setExpectedDeliveryDateFrom(request.getExpectedDeliveryDateFrom());
        copy.setExpectedDeliveryDateTo(request.getExpectedDeliveryDateTo());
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

package com.dms.backend.enums;

/**
 * Enumeration of all auditable actions in the DMS.
 *
 * <p>Actions are classified as mandatory or optional:
 * <ul>
 *   <li><b>Mandatory</b> — must always be logged with {@code REQUIRES_NEW} propagation,
 *       even if the main business transaction rolls back.</li>
 *   <li><b>Optional</b> — should be logged but are not system-critical.</li>
 * </ul>
 */
public enum AuditAction {

    // -------------------------------------------------------------------------
    // Authentication — MANDATORY
    // -------------------------------------------------------------------------

    /** Successful user login. */
    LOGIN_SUCCESS,

    /** Failed login attempt (bad credentials, inactive user, or inactive dealer). */
    LOGIN_FAILURE,

    /** User logout. */
    LOGOUT,

    /** User password reset. */
    PASSWORD_RESET,

    // -------------------------------------------------------------------------
    // User lifecycle — MANDATORY
    // -------------------------------------------------------------------------

    /** User status changed (activated, deactivated, or blocked). */
    USER_STATUS_CHANGED,

    /** User's role assignment changed. */
    ROLE_ASSIGNMENT_CHANGED,

    // -------------------------------------------------------------------------
    // Dealer lifecycle — MANDATORY
    // -------------------------------------------------------------------------

    /** Dealer status changed (activated, deactivated, or suspended). */
    DEALER_STATUS_CHANGED,

    // -------------------------------------------------------------------------
    // RBAC — MANDATORY
    // -------------------------------------------------------------------------

    /** Permission record created or deleted. */
    PERMISSION_MODIFIED,

    // -------------------------------------------------------------------------
    // Booking / Insurance / Exchange — MANDATORY
    // -------------------------------------------------------------------------

    /** Booking confirmed. */
    BOOKING_CONFIRMED,

    /** Booking cancelled. */
    BOOKING_CANCELLED,

    /** Insurance details approved. */
    INSURANCE_APPROVED,

    /** Insurance details rejected. */
    INSURANCE_REJECTED,

    /** Exchange valuation approved. */
    EXCHANGE_APPROVED,

    /** Exchange valuation rejected. */
    EXCHANGE_REJECTED,

    /** Admin overrides a dealer-level action. */
    ADMIN_OVERRIDE,

    // -------------------------------------------------------------------------
    // Optional actions
    // -------------------------------------------------------------------------

    /** User profile updated (optional). */
    USER_PROFILE_UPDATED,

    /** Dealer profile updated (optional). */
    DEALER_PROFILE_UPDATED,

    /** Customer record created (optional). */
    CUSTOMER_CREATED,

    /** Customer record updated (optional). */
    CUSTOMER_UPDATED,

    /** Lead created (optional). */
    LEAD_CREATED,

    /** Lead updated (optional). */
    LEAD_UPDATED,

    /** Lead assigned to an employee (optional). */
    LEAD_ASSIGNED,

    /** Lead stage changed (optional). */
    LEAD_STAGE_CHANGED,

    /** Lead soft-deleted (optional). */
    LEAD_SOFT_DELETED,

    /** Quotation created (optional). */
    QUOTATION_CREATED,

    /** Quotation revised (optional). */
    QUOTATION_REVISED,

    /** Quotation accepted (optional). */
    QUOTATION_ACCEPTED,

    /** Quotation rejected (optional). */
    QUOTATION_REJECTED,

    /** Quotation soft-deleted (optional). */
    QUOTATION_SOFT_DELETED,

    /** Booking created (optional). */
    BOOKING_CREATED,

    /** Booking updated (optional). */
    BOOKING_UPDATED,

    /** Booking status changed (optional). */
    BOOKING_STATUS_CHANGED,

    /** Booking soft-deleted (optional). */
    BOOKING_SOFT_DELETED,

    /** Menu visibility updated (optional). */
    MENU_VISIBILITY_CHANGED,

    /** Refresh token rotated (optional). */
    TOKEN_REFRESH
}

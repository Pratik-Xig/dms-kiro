package com.dms.backend.enums;

/**
 * Quotation lifecycle status with explicit state machine.
 *
 * <p>Terminal stages: REJECTED, EXPIRED, CONVERTED_TO_BOOKING
 */
public enum QuotationStatus {
    DRAFT,
    QUOTED,
    ACCEPTED,
    REJECTED,
    EXPIRED,
    CONVERTED_TO_BOOKING
}

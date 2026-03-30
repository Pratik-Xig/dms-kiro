package com.dms.backend.enums;

/**
 * Allowed sort fields for booking search endpoint.
 */
public enum BookingSortField {
    STATUS("status"),
    BOOKING_DATE("bookingDate"),
    BOOKING_AMOUNT("bookingAmount"),
    EXPECTED_DELIVERY_DATE("expectedDeliveryDate"),
    CREATED_AT("createdAt"),
    UPDATED_AT("updatedAt");

    private final String fieldName;

    BookingSortField(String fieldName) {
        this.fieldName = fieldName;
    }

    public String getFieldName() {
        return fieldName;
    }

    public static java.util.Set<String> allowedValues() {
        java.util.Set<String> set = new java.util.HashSet<>();
        for (BookingSortField f : values()) {
            set.add(f.getFieldName());
        }
        return java.util.Collections.unmodifiableSet(set);
    }
}

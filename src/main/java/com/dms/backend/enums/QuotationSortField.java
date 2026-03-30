package com.dms.backend.enums;

/**
 * Allowed sort fields for quotation search endpoint.
 */
public enum QuotationSortField {
    STATUS("status"),
    TOTAL_AMOUNT("totalAmount"),
    VALID_UNTIL("validUntil"),
    CREATED_AT("createdAt"),
    UPDATED_AT("updatedAt");

    private final String fieldName;

    QuotationSortField(String fieldName) {
        this.fieldName = fieldName;
    }

    public String getFieldName() {
        return fieldName;
    }

    public static java.util.Set<String> allowedValues() {
        java.util.Set<String> set = new java.util.HashSet<>();
        for (QuotationSortField f : values()) {
            set.add(f.getFieldName());
        }
        return java.util.Collections.unmodifiableSet(set);
    }
}

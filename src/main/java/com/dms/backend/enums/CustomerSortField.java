package com.dms.backend.enums;

/**
 * Allowed sort fields for customer search endpoint.
 */
public enum CustomerSortField {
    FULL_NAME("fullName"),
    MOBILE_NUMBER("mobileNumber"),
    SOURCE("source"),
    ASSIGNED_EMPLOYEE_ID("assignedEmployee.id"),
    CREATED_AT("createdAt"),
    UPDATED_AT("updatedAt");

    private final String fieldName;

    CustomerSortField(String fieldName) {
        this.fieldName = fieldName;
    }

    public String getFieldName() {
        return fieldName;
    }

    public static java.util.Set<String> allowedValues() {
        java.util.Set<String> set = new java.util.HashSet<>();
        for (CustomerSortField f : values()) {
            set.add(f.getFieldName());
        }
        return java.util.Collections.unmodifiableSet(set);
    }
}

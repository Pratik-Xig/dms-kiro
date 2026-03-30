package com.dms.backend.enums;

/**
 * Allowed sort fields for dealer list endpoint.
 */
public enum DealerSortField {
    NAME("name"),
    CODE("code"),
    STATUS("status"),
    CREATED_AT("createdAt");

    private final String fieldName;

    DealerSortField(String fieldName) {
        this.fieldName = fieldName;
    }

    public String getFieldName() {
        return fieldName;
    }

    public static java.util.Set<String> allowedValues() {
        java.util.Set<String> set = new java.util.HashSet<>();
        for (DealerSortField f : values()) {
            set.add(f.getFieldName());
        }
        return java.util.Collections.unmodifiableSet(set);
    }
}

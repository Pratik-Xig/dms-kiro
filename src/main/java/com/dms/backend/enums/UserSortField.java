package com.dms.backend.enums;

/**
 * Allowed sort fields for the User list endpoint.
 * Used by {@code UserPredicateBuilder} and {@code PaginationUtil} to validate
 * the {@code sortField} value in {@code UserFilterRequest}.
 */
public enum UserSortField {
    NAME("name"),
    EMAIL("email"),
    STATUS("status"),
    CREATED_AT("createdAt");

    private final String fieldName;

    UserSortField(String fieldName) {
        this.fieldName = fieldName;
    }

    public String getFieldName() {
        return fieldName;
    }

    /** Returns the set of all allowed field name strings for PaginationUtil. */
    public static java.util.Set<String> allowedValues() {
        java.util.Set<String> set = new java.util.HashSet<>();
        for (UserSortField f : values()) {
            set.add(f.getFieldName());
        }
        return java.util.Collections.unmodifiableSet(set);
    }
}

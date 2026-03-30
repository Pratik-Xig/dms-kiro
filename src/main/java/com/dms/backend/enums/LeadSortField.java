package com.dms.backend.enums;

/**
 * Allowed sort fields for lead search endpoint.
 */
public enum LeadSortField {
    STAGE("stage"),
    SOURCE("source"),
    PRIORITY("priority"),
    NEXT_FOLLOW_UP_AT("nextFollowUpAt"),
    CREATED_AT("createdAt"),
    UPDATED_AT("updatedAt");

    private final String fieldName;

    LeadSortField(String fieldName) {
        this.fieldName = fieldName;
    }

    public String getFieldName() {
        return fieldName;
    }

    public static java.util.Set<String> allowedValues() {
        java.util.Set<String> set = new java.util.HashSet<>();
        for (LeadSortField f : values()) {
            set.add(f.getFieldName());
        }
        return java.util.Collections.unmodifiableSet(set);
    }
}

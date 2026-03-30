package com.dms.backend.enums;

/**
 * Allowed sort fields for employee search endpoint.
 */
public enum EmployeeSortField {
    EMPLOYEE_CODE("employeeCode"),
    DESIGNATION("designation"),
    DEPARTMENT("department"),
    JOINING_DATE("joiningDate"),
    CREATED_AT("createdAt");

    private final String fieldName;

    EmployeeSortField(String fieldName) {
        this.fieldName = fieldName;
    }

    public String getFieldName() {
        return fieldName;
    }

    public static java.util.Set<String> allowedValues() {
        java.util.Set<String> set = new java.util.HashSet<>();
        for (EmployeeSortField f : values()) {
            set.add(f.getFieldName());
        }
        return java.util.Collections.unmodifiableSet(set);
    }
}

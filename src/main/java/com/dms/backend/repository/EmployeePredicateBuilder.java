package com.dms.backend.repository;

import com.dms.backend.dto.EmployeeFilterRequest;
import com.dms.backend.entity.QEmployee;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Predicate;
import org.springframework.stereotype.Component;

/**
 * Module-specific QueryDSL predicate builder for employee filtering.
 */
@Component
public class EmployeePredicateBuilder {

    public Predicate build(EmployeeFilterRequest filter) {
        QEmployee employee = QEmployee.employee;
        BooleanBuilder builder = new BooleanBuilder();

        builder.and(employee.deletedAt.isNull());

        if (filter == null) {
            return builder;
        }

        if (filter.getDealerId() != null) {
            builder.and(employee.dealer.id.eq(filter.getDealerId()));
        }

        if (filter.getUserStatus() != null) {
            builder.and(employee.user.status.eq(filter.getUserStatus()));
        }

        if (filter.getDepartment() != null && !filter.getDepartment().isBlank()) {
            builder.and(employee.department.equalsIgnoreCase(filter.getDepartment().trim()));
        }

        if (filter.getDesignation() != null && !filter.getDesignation().isBlank()) {
            builder.and(employee.designation.equalsIgnoreCase(filter.getDesignation().trim()));
        }

        return builder;
    }
}

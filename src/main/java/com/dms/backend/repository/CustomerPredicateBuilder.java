package com.dms.backend.repository;

import com.dms.backend.dto.CustomerFilterRequest;
import com.dms.backend.entity.QCustomer;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Predicate;
import org.springframework.stereotype.Component;

/**
 * Module-specific QueryDSL predicate builder for customer filtering.
 */
@Component
public class CustomerPredicateBuilder {

    public Predicate build(CustomerFilterRequest filter) {
        QCustomer customer = QCustomer.customer;
        BooleanBuilder builder = new BooleanBuilder();

        builder.and(customer.deletedAt.isNull());

        if (filter == null) {
            return builder;
        }

        if (filter.getDealerId() != null) {
            builder.and(customer.dealer.id.eq(filter.getDealerId()));
        }

        if (filter.getAssignedEmployeeId() != null) {
            builder.and(customer.assignedEmployee.id.eq(filter.getAssignedEmployeeId()));
        }

        if (filter.getSource() != null && !filter.getSource().isBlank()) {
            builder.and(customer.source.equalsIgnoreCase(filter.getSource().trim()));
        }

        if (filter.getKeyword() != null && !filter.getKeyword().isBlank()) {
            String keyword = filter.getKeyword().trim();
            builder.and(
                    customer.fullName.containsIgnoreCase(keyword)
                            .or(customer.mobileNumber.containsIgnoreCase(keyword))
                            .or(customer.email.containsIgnoreCase(keyword))
                            .or(customer.customerCode.containsIgnoreCase(keyword))
            );
        }

        return builder;
    }
}

package com.dms.backend.repository;

import com.dms.backend.dto.LeadFilterRequest;
import com.dms.backend.entity.QLead;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Predicate;
import org.springframework.stereotype.Component;

/**
 * Module-specific QueryDSL predicate builder for lead filtering.
 */
@Component
public class LeadPredicateBuilder {

    public Predicate build(LeadFilterRequest filter) {
        QLead lead = QLead.lead;
        BooleanBuilder builder = new BooleanBuilder();

        builder.and(lead.deletedAt.isNull());

        if (filter == null) {
            return builder;
        }

        if (filter.getDealerId() != null) {
            builder.and(lead.dealer.id.eq(filter.getDealerId()));
        }

        if (filter.getCustomerId() != null) {
            builder.and(lead.customer.id.eq(filter.getCustomerId()));
        }

        if (filter.getAssignedEmployeeId() != null) {
            builder.and(lead.assignedEmployee.id.eq(filter.getAssignedEmployeeId()));
        }

        if (filter.getStage() != null) {
            builder.and(lead.stage.eq(filter.getStage()));
        }

        if (filter.getSource() != null && !filter.getSource().isBlank()) {
            builder.and(lead.source.equalsIgnoreCase(filter.getSource().trim()));
        }

        if (filter.getPriority() != null && !filter.getPriority().isBlank()) {
            builder.and(lead.priority.equalsIgnoreCase(filter.getPriority().trim()));
        }

        if (filter.getKeyword() != null && !filter.getKeyword().isBlank()) {
            String keyword = filter.getKeyword().trim();
            builder.and(
                    lead.leadCode.containsIgnoreCase(keyword)
                            .or(lead.title.containsIgnoreCase(keyword))
                            .or(lead.interestedModel.containsIgnoreCase(keyword))
                            .or(lead.notes.containsIgnoreCase(keyword))
                            .or(lead.customer.fullName.containsIgnoreCase(keyword))
                            .or(lead.customer.mobileNumber.containsIgnoreCase(keyword))
            );
        }

        return builder;
    }
}

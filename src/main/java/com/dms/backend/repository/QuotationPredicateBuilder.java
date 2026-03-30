package com.dms.backend.repository;

import com.dms.backend.dto.QuotationFilterRequest;
import com.dms.backend.entity.QQuotation;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Predicate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Module-specific QueryDSL predicate builder for quotation filtering.
 */
@Component
public class QuotationPredicateBuilder {

    public Predicate build(QuotationFilterRequest filter) {
        QQuotation quotation = QQuotation.quotation;
        BooleanBuilder builder = new BooleanBuilder();

        builder.and(quotation.deletedAt.isNull());

        if (filter == null) {
            return builder;
        }

        if (filter.getDealerId() != null) {
            builder.and(quotation.dealer.id.eq(filter.getDealerId()));
        }

        if (filter.getLeadId() != null) {
            builder.and(quotation.lead.id.eq(filter.getLeadId()));
        }

        if (filter.getCustomerId() != null) {
            builder.and(quotation.customer.id.eq(filter.getCustomerId()));
        }

        if (filter.getAssignedEmployeeId() != null) {
            builder.and(quotation.lead.assignedEmployee.id.eq(filter.getAssignedEmployeeId()));
        }

        if (filter.getStatus() != null) {
            builder.and(quotation.status.eq(filter.getStatus()));
        }

        if (filter.getValidUntilBefore() != null && !filter.getValidUntilBefore().isBlank()) {
            try {
                LocalDateTime validUntilBefore = LocalDateTime.parse(filter.getValidUntilBefore(), DateTimeFormatter.ISO_LOCAL_DATE_TIME);
                builder.and(quotation.validUntil.loe(validUntilBefore));
            } catch (Exception e) {
                // Silently skip invalid date format
            }
        }

        if (filter.getValidUntilAfter() != null && !filter.getValidUntilAfter().isBlank()) {
            try {
                LocalDateTime validUntilAfter = LocalDateTime.parse(filter.getValidUntilAfter(), DateTimeFormatter.ISO_LOCAL_DATE_TIME);
                builder.and(quotation.validUntil.goe(validUntilAfter));
            } catch (Exception e) {
                // Silently skip invalid date format
            }
        }

        if (filter.getKeyword() != null && !filter.getKeyword().isBlank()) {
            String keyword = filter.getKeyword().trim();
            builder.and(
                    quotation.quotationCode.containsIgnoreCase(keyword)
                            .or(quotation.lead.leadCode.containsIgnoreCase(keyword))
                            .or(quotation.customer.fullName.containsIgnoreCase(keyword))
            );
        }

        return builder;
    }
}

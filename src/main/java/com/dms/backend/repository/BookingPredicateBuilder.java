package com.dms.backend.repository;

import com.dms.backend.dto.BookingFilterRequest;
import com.dms.backend.entity.QBooking;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Predicate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Module-specific QueryDSL predicate builder for booking filtering.
 */
@Component
public class BookingPredicateBuilder {

    public Predicate build(BookingFilterRequest filter) {
        QBooking booking = QBooking.booking;
        BooleanBuilder builder = new BooleanBuilder();

        builder.and(booking.deletedAt.isNull());

        if (filter == null) {
            return builder;
        }

        if (filter.getDealerId() != null) {
            builder.and(booking.dealer.id.eq(filter.getDealerId()));
        }

        if (filter.getQuotationId() != null) {
            builder.and(booking.quotation.id.eq(filter.getQuotationId()));
        }

        if (filter.getLeadId() != null) {
            builder.and(booking.lead.id.eq(filter.getLeadId()));
        }

        if (filter.getCustomerId() != null) {
            builder.and(booking.customer.id.eq(filter.getCustomerId()));
        }

        if (filter.getAssignedEmployeeId() != null) {
            builder.and(booking.lead.assignedEmployee.id.eq(filter.getAssignedEmployeeId()));
        }

        if (filter.getStatus() != null) {
            builder.and(booking.status.eq(filter.getStatus()));
        }

        if (filter.getBookingDateFrom() != null && !filter.getBookingDateFrom().isBlank()) {
            try {
                LocalDateTime bookingDateFrom = LocalDateTime.parse(filter.getBookingDateFrom(), DateTimeFormatter.ISO_LOCAL_DATE_TIME);
                builder.and(booking.bookingDate.goe(bookingDateFrom));
            } catch (Exception e) {
                // Silently skip invalid date format
            }
        }

        if (filter.getBookingDateTo() != null && !filter.getBookingDateTo().isBlank()) {
            try {
                LocalDateTime bookingDateTo = LocalDateTime.parse(filter.getBookingDateTo(), DateTimeFormatter.ISO_LOCAL_DATE_TIME);
                builder.and(booking.bookingDate.loe(bookingDateTo));
            } catch (Exception e) {
                // Silently skip invalid date format
            }
        }

        if (filter.getExpectedDeliveryDateFrom() != null && !filter.getExpectedDeliveryDateFrom().isBlank()) {
            try {
                LocalDateTime expectedFrom = LocalDateTime.parse(filter.getExpectedDeliveryDateFrom(), DateTimeFormatter.ISO_LOCAL_DATE_TIME);
                builder.and(booking.expectedDeliveryDate.goe(expectedFrom));
            } catch (Exception e) {
                // Silently skip invalid date format
            }
        }

        if (filter.getExpectedDeliveryDateTo() != null && !filter.getExpectedDeliveryDateTo().isBlank()) {
            try {
                LocalDateTime expectedTo = LocalDateTime.parse(filter.getExpectedDeliveryDateTo(), DateTimeFormatter.ISO_LOCAL_DATE_TIME);
                builder.and(booking.expectedDeliveryDate.loe(expectedTo));
            } catch (Exception e) {
                // Silently skip invalid date format
            }
        }

        if (filter.getKeyword() != null && !filter.getKeyword().isBlank()) {
            String keyword = filter.getKeyword().trim();
            builder.and(
                    booking.bookingCode.containsIgnoreCase(keyword)
                            .or(booking.quotation.quotationCode.containsIgnoreCase(keyword))
                            .or(booking.lead.leadCode.containsIgnoreCase(keyword))
                            .or(booking.customer.fullName.containsIgnoreCase(keyword))
            );
        }

        return builder;
    }
}

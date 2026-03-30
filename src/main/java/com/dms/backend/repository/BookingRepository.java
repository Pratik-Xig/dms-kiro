package com.dms.backend.repository;

import com.dms.backend.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import java.util.Optional;

/**
 * Repository for Booking entities.
 */
public interface BookingRepository extends JpaRepository<Booking, Long>,
        QuerydslPredicateExecutor<Booking> {

    Optional<Booking> findByIdAndDeletedAtIsNull(Long id);

    Optional<Booking> findByBookingCodeAndDealerIdAndDeletedAtIsNull(String bookingCode, Long dealerId);

    Optional<Booking> findByQuotationIdAndDeletedAtIsNull(Long quotationId);

    boolean existsByDealerIdAndBookingCodeAndDeletedAtIsNull(Long dealerId, String bookingCode);

    boolean existsByQuotationIdAndDeletedAtIsNull(Long quotationId);
}

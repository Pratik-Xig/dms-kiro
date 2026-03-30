package com.dms.backend.repository;

import com.dms.backend.entity.Quotation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import java.util.Optional;

/**
 * Repository for Quotation entities.
 */
public interface QuotationRepository extends JpaRepository<Quotation, Long>,
        QuerydslPredicateExecutor<Quotation> {

    Optional<Quotation> findByIdAndDeletedAtIsNull(Long id);

    Optional<Quotation> findByQuotationCodeAndDealerIdAndDeletedAtIsNull(String quotationCode, Long dealerId);

    boolean existsByDealerIdAndQuotationCodeAndDeletedAtIsNull(Long dealerId, String quotationCode);
}

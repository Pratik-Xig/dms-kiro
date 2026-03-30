package com.dms.backend.repository;

import com.dms.backend.entity.Lead;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import java.util.Optional;

/**
 * Repository for Lead entities.
 */
public interface LeadRepository extends JpaRepository<Lead, Long>,
        QuerydslPredicateExecutor<Lead> {

    Optional<Lead> findByIdAndDeletedAtIsNull(Long id);

    Optional<Lead> findByLeadCodeAndDealerIdAndDeletedAtIsNull(String leadCode, Long dealerId);

    boolean existsByDealerIdAndLeadCodeAndDeletedAtIsNull(Long dealerId, String leadCode);
}

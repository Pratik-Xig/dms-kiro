package com.dms.backend.repository;

import com.dms.backend.entity.Dealer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import java.util.Optional;

/**
 * Repository for {@link Dealer} entities.
 *
 * <p>All find methods exposed through the public API use
 * {@code AndDeletedAtIsNull} variants to exclude soft-deleted records.
 * The {@code existsByCode} method (without the null check) is used for
 * duplicate code detection including soft-deleted records.
 *
 * <p>Extends {@link QuerydslPredicateExecutor} to support dynamic
 * multi-field filtering via {@code DealerPredicateBuilder} (Task 36).
 */
public interface DealerRepository extends JpaRepository<Dealer, Long>,
        QuerydslPredicateExecutor<Dealer> {

    /** Internal helper: find an active (non-soft-deleted) dealer by code. */
    Optional<Dealer> findByCodeAndDeletedAtIsNull(String code);

    /** Find an active (non-soft-deleted) dealer by ID. */
    Optional<Dealer> findByIdAndDeletedAtIsNull(Long id);

    /** Check code uniqueness among active records. */
    boolean existsByCodeAndDeletedAtIsNull(String code);

    /**
     * Check code uniqueness including soft-deleted records.
     * Used during dealer creation to prevent code reuse.
     */
    boolean existsByCode(String code);
}

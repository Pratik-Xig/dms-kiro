package com.dms.backend.repository;

import com.dms.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import java.util.Optional;

/**
 * Repository for {@link User} entities.
 *
 * <p>All find methods that are exposed through the public API use
 * {@code AndDeletedAtIsNull} variants to exclude soft-deleted records.
 * The {@code existsByEmail} method (without the null check) is used for
 * duplicate email detection including soft-deleted records, preventing
 * email reuse after soft deletion.
 *
 * <p>Extends {@link QuerydslPredicateExecutor} to support dynamic
 * multi-field filtering via {@code UserPredicateBuilder} (Task 30).
 */
public interface UserRepository extends JpaRepository<User, Long>,
        QuerydslPredicateExecutor<User> {

    /** Find an active (non-soft-deleted) user by email. Used by UserDetailsServiceImpl. */
    Optional<User> findByEmailAndDeletedAtIsNull(String email);

    /** Find an active (non-soft-deleted) user by ID. Used by public API lookups. */
    Optional<User> findByIdAndDeletedAtIsNull(Long id);

    /** Check email uniqueness among active records. */
    boolean existsByEmailAndDeletedAtIsNull(String email);

    /**
     * Check email uniqueness including soft-deleted records.
     * Used during user creation to prevent email reuse.
     */
    boolean existsByEmail(String email);

    // QuerydslPredicateExecutor provides:
    //   Page<User> findAll(Predicate predicate, Pageable pageable)
    // Used by UserServiceImpl.listUsers via UserPredicateBuilder (Task 30).
}

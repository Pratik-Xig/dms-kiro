package com.dms.backend.repository;

import com.dms.backend.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import java.util.Optional;

/**
 * Repository for customer entities.
 */
public interface CustomerRepository extends JpaRepository<Customer, Long>,
        QuerydslPredicateExecutor<Customer> {

    Optional<Customer> findByIdAndDeletedAtIsNull(Long id);

    Optional<Customer> findByCustomerCodeAndDealerIdAndDeletedAtIsNull(String customerCode, Long dealerId);

    boolean existsByDealerIdAndCustomerCodeAndDeletedAtIsNull(Long dealerId, String customerCode);

    boolean existsByDealerIdAndMobileNumberAndDeletedAtIsNull(Long dealerId, String mobileNumber);

    boolean existsByDealerIdAndMobileNumberAndDeletedAtIsNullAndIdNot(Long dealerId, String mobileNumber, Long id);
}

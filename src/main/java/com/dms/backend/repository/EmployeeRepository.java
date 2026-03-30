package com.dms.backend.repository;

import com.dms.backend.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;

import java.util.Optional;

/**
 * Repository for Employee entities.
 */
public interface EmployeeRepository extends JpaRepository<Employee, Long>,
        QuerydslPredicateExecutor<Employee> {

    Optional<Employee> findByIdAndDeletedAtIsNull(Long id);

    Optional<Employee> findByUserIdAndDeletedAtIsNull(Long userId);

    boolean existsByUserIdAndDeletedAtIsNull(Long userId);

    boolean existsByEmployeeCode(String employeeCode);
}

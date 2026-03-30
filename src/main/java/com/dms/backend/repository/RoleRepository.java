package com.dms.backend.repository;

import com.dms.backend.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Repository for {@link Role} entities.
 *
 * <p>Roles are seeded at startup and never mutated through the application.
 * No delete methods are exposed.
 */
public interface RoleRepository extends JpaRepository<Role, Long> {

    Optional<Role> findByName(String name);

    boolean existsByName(String name);
}

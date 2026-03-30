package com.dms.backend.service;

import com.dms.backend.entity.Role;

import java.util.List;

/**
 * Contract for role lookup operations.
 *
 * <p>Roles are seeded at startup (ADMIN, DEALER, EMPLOYEE) and are read-only
 * through the application. No mutation methods are defined here.
 */
public interface RoleService {

    /** Returns all roles. */
    List<Role> listAllRoles();

    /** Returns a role by ID, or throws {@code ResourceNotFoundException}. */
    Role findById(Long id);

    /** Returns a role by name, or throws {@code ResourceNotFoundException}. */
    Role findByName(String name);
}

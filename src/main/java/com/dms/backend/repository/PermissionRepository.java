package com.dms.backend.repository;

import com.dms.backend.entity.Permission;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository for {@link Permission} entities.
 *
 * <p>Used by {@code PermissionServiceImpl} to load and cache the full
 * permission set for a given role name.
 */
public interface PermissionRepository extends JpaRepository<Permission, Long> {

    /**
     * Returns all permissions for the given role name.
     * Result is cached per role name in {@code PermissionServiceImpl}.
     */
    List<Permission> findAllByRoleName(String roleName);

    /**
     * Checks whether a specific module+action permission exists for a role.
     * Used as a fast existence check before the cached lookup.
     */
    boolean existsByRoleNameAndModuleAndAction(String roleName, String module, String action);
}

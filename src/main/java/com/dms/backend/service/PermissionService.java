package com.dms.backend.service;

import com.dms.backend.entity.Permission;

import java.util.List;

/**
 * Contract for role-based permission checks.
 *
 * <p>Results are cached per role name in the {@code permissions} Caffeine cache.
 * Cache is evicted explicitly when permissions are modified and expires via TTL
 * as a safety net.
 *
 * <p>This service handles Step 1 of the two-step authorization pattern:
 * coarse role-level permission checks. Step 2 (fine-grained dealer/scope checks)
 * lives in individual {@code ServiceImpl} classes.
 */
public interface PermissionService {

    /**
     * Returns {@code true} if the given role holds the specified module+action permission.
     *
     * <p>Result is cached under the {@code permissions} cache keyed by {@code roleName}.
     *
     * @param roleName the role name (e.g., "ADMIN", "DEALER", "EMPLOYEE")
     * @param module   the module name (e.g., "USER", "LEAD")
     * @param action   the action name (e.g., "CREATE", "READ")
     * @return {@code true} if the permission exists
     */
    boolean hasPermission(String roleName, String module, String action);

    /**
     * Returns all permissions for the given role.
     * Result is cached under the {@code permissions} cache keyed by {@code roleName}.
     *
     * @param roleName the role name
     * @return list of {@link Permission} records for the role
     */
    List<Permission> getPermissionsForRole(String roleName);

    /**
     * Explicitly evicts the {@code permissions} cache entry for the given role.
     * Called when a permission record is created or deleted for that role.
     *
     * @param roleName the role whose cache entry should be evicted
     */
    void evictPermissionCache(String roleName);
}

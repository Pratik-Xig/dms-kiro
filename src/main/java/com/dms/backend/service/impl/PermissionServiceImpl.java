package com.dms.backend.service.impl;

import com.dms.backend.config.CacheConfig;
import com.dms.backend.entity.Permission;
import com.dms.backend.repository.PermissionRepository;
import com.dms.backend.service.PermissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Implementation of {@link PermissionService}.
 *
 * <p>Permission lookups are cached per role name using the {@code permissions}
 * Caffeine cache defined in {@link CacheConfig}. The cache is populated on first
 * access and evicted explicitly when permissions change. TTL provides a safety net.
 *
 * <p>This service is intentionally read-heavy and write-rare. Permissions are
 * seeded at startup and only modified by Admin through the permission management API
 * (future module). No mutation methods are defined here — they belong in the
 * permission management service when that module is implemented.
 */
@Service
@RequiredArgsConstructor
public class PermissionServiceImpl implements PermissionService {

    private final PermissionRepository permissionRepository;

    /**
     * {@inheritDoc}
     *
     * <p>Loads the full permission list for the role from cache (or DB on miss),
     * then checks whether any entry matches the given module and action.
     * This avoids a separate DB query per permission check.
     */
    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = CacheConfig.CACHE_PERMISSIONS, key = "#roleName")
    public List<Permission> getPermissionsForRole(String roleName) {
        return permissionRepository.findAllByRoleName(roleName);
    }

    /**
     * {@inheritDoc}
     *
     * <p>Delegates to {@link #getPermissionsForRole} so the result is cached.
     * Checks the in-memory list rather than issuing a second DB query.
     */
    @Override
    @Transactional(readOnly = true)
    public boolean hasPermission(String roleName, String module, String action) {
        return getPermissionsForRole(roleName).stream()
                .anyMatch(p -> p.getModule().equals(module) && p.getAction().equals(action));
    }

    /**
     * {@inheritDoc}
     *
     * <p>Evicts the cached permission list for the role so the next call
     * to {@link #getPermissionsForRole} fetches fresh data from the DB.
     */
    @Override
    @CacheEvict(value = CacheConfig.CACHE_PERMISSIONS, key = "#roleName")
    public void evictPermissionCache(String roleName) {
        // Eviction is handled by the @CacheEvict annotation.
        // This method is called by the permission management service (future module)
        // after creating or deleting a permission record.
    }
}

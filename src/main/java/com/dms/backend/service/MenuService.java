package com.dms.backend.service;

import com.dms.backend.entity.Menu;

import java.util.List;

/**
 * Contract for role-aware menu visibility operations.
 *
 * <p>Menu items are stored in the database and fetched dynamically after login.
 * Results are cached per role name in the {@code menus} Caffeine cache.
 *
 * <p>Admin can control visibility, display order, label, and active flag
 * without a code change. Admin cannot set a menu path to a value not in
 * {@link com.dms.backend.enums.AllowedMenuPaths}.
 */
public interface MenuService {

    /**
     * Returns all active menu items visible to the given role, ordered by display order.
     *
     * <p>Result is cached under the {@code menus} cache keyed by {@code roleName}.
     *
     * @param roleName the role name (e.g., "ADMIN", "DEALER", "EMPLOYEE")
     * @return ordered list of visible, active {@link Menu} items for the role
     */
    List<Menu> getMenusForRole(String roleName);

    /**
     * Updates the visibility of a menu item for a specific role.
     *
     * <p>Evicts the {@code menus} cache for the affected role.
     * Writes an optional audit log entry.
     *
     * @param menuId  the menu item ID
     * @param roleId  the role ID
     * @param visible the new visibility value
     */
    void updateVisibility(Long menuId, Long roleId, boolean visible);

    /**
     * Updates the display metadata of a menu item (label, order, icon, active flag).
     *
     * <p>Does NOT allow changing {@code path} to a value not in
     * {@link com.dms.backend.enums.AllowedMenuPaths}. Throws
     * {@link com.dms.backend.exception.BusinessRuleException} if an invalid path is provided.
     *
     * <p>Evicts the {@code menus} cache for all roles after update.
     *
     * @param menuId       the menu item ID
     * @param displayLabel new display label (nullable — no change if null)
     * @param displayOrder new display order (nullable — no change if null)
     * @param icon         new icon (nullable — no change if null)
     * @param active       new active flag (nullable — no change if null)
     */
    void updateMenuMetadata(Long menuId, String displayLabel, Integer displayOrder,
                            String icon, Boolean active);

    /**
     * Explicitly evicts the {@code menus} cache entry for the given role.
     *
     * @param roleName the role whose cache entry should be evicted
     */
    void evictMenuCache(String roleName);
}

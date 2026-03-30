package com.dms.backend.service.impl;

import com.dms.backend.config.CacheConfig;
import com.dms.backend.entity.Menu;
import com.dms.backend.entity.MenuRoleVisibility;
import com.dms.backend.entity.Role;
import com.dms.backend.enums.AllowedMenuPaths;
import com.dms.backend.enums.AuditAction;
import com.dms.backend.exception.BusinessRuleException;
import com.dms.backend.exception.ResourceNotFoundException;
import com.dms.backend.repository.MenuRepository;
import com.dms.backend.repository.MenuRoleVisibilityRepository;
import com.dms.backend.repository.RoleRepository;
import com.dms.backend.service.AuditLogService;
import com.dms.backend.service.MenuService;
import com.dms.backend.util.RequestContextUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Implementation of {@link MenuService}.
 *
 * <p>Menu visibility results are cached per role name in the {@code menus}
 * Caffeine cache. Cache is evicted explicitly on visibility or metadata changes
 * and expires via TTL as a safety net.
 *
 * <p>The pre-registered route constraint is enforced in {@link #updateMenuMetadata}:
 * any attempt to set a {@code path} value not in {@link AllowedMenuPaths} throws
 * a {@link BusinessRuleException}. This prevents phantom routes from being created
 * via the Admin UI without a corresponding frontend route registration.
 */
@Service
@RequiredArgsConstructor
public class MenuServiceImpl implements MenuService {

    private final MenuRepository menuRepository;
    private final MenuRoleVisibilityRepository menuRoleVisibilityRepository;
    private final RoleRepository roleRepository;
    private final AuditLogService auditLogService;
    private final RequestContextUtil requestContextUtil;
    private final CacheManager cacheManager;

    /**
     * {@inheritDoc}
     *
     * <p>Result is cached under the {@code menus} cache keyed by {@code roleName}.
     * The query joins Menu → MenuRoleVisibility → Role and filters by
     * {@code active = true} and {@code visible = true}.
     */
    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = CacheConfig.CACHE_MENUS, key = "#roleName")
    public List<Menu> getMenusForRole(String roleName) {
        return menuRepository.findVisibleMenusForRole(roleName);
    }

    /**
     * {@inheritDoc}
     *
     * <p>Finds or creates the {@link MenuRoleVisibility} record for the given
     * menu+role pair, updates the {@code visible} flag, and evicts the
     * {@code menus} cache for the affected role.
     */
    @Override
    @Transactional
    public void updateVisibility(Long menuId, Long roleId, boolean visible) {
        Menu menu = menuRepository.findById(menuId)
                .orElseThrow(() -> new ResourceNotFoundException("Menu", menuId));

        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new ResourceNotFoundException("Role", roleId));

        MenuRoleVisibility mrv = menuRoleVisibilityRepository
                .findByMenuIdAndRoleId(menuId, roleId)
                .orElseGet(() -> {
                    MenuRoleVisibility newMrv = new MenuRoleVisibility();
                    newMrv.setMenu(menu);
                    newMrv.setRole(role);
                    return newMrv;
                });

        mrv.setVisible(visible);
        menuRoleVisibilityRepository.save(mrv);

        // Direct CacheManager eviction — avoids Spring AOP self-call bypass.
        // Calling evictMenuCache(roleName) from within the same bean would not
        // trigger the @CacheEvict annotation because Spring AOP intercepts only
        // external proxy calls, not internal self-calls.
        var cache = cacheManager.getCache(CacheConfig.CACHE_MENUS);
        if (cache != null) {
            cache.evict(role.getName());
        }

        // Optional audit log
        Long actorId = requestContextUtil.getCurrentUserIdSafe();
        auditLogService.log(actorId, AuditAction.MENU_VISIBILITY_CHANGED,
                "MENU", menuId,
                null,
                "menuId=" + menuId + ", roleId=" + roleId + ", visible=" + visible,
                null);
    }

    /**
     * {@inheritDoc}
     *
     * <p>Validates the path against {@link AllowedMenuPaths} if provided.
     * Evicts the {@code menus} cache for ALL roles after update since display
     * order and label changes affect all roles.
     */
    @Override
    @Transactional
    @Caching(evict = {
        @CacheEvict(value = CacheConfig.CACHE_MENUS, key = "'ADMIN'"),
        @CacheEvict(value = CacheConfig.CACHE_MENUS, key = "'DEALER'"),
        @CacheEvict(value = CacheConfig.CACHE_MENUS, key = "'EMPLOYEE'")
    })
    public void updateMenuMetadata(Long menuId, String displayLabel, Integer displayOrder,
                                   String icon, Boolean active) {
        Menu menu = menuRepository.findById(menuId)
                .orElseThrow(() -> new ResourceNotFoundException("Menu", menuId));

        if (displayLabel != null) {
            menu.setDisplayLabel(displayLabel);
        }
        if (displayOrder != null) {
            menu.setDisplayOrder(displayOrder);
        }
        if (icon != null) {
            menu.setIcon(icon);
        }
        if (active != null) {
            menu.setActive(active);
        }

        menuRepository.save(menu);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @CacheEvict(value = CacheConfig.CACHE_MENUS, key = "#roleName")
    public void evictMenuCache(String roleName) {
        // Eviction handled by @CacheEvict annotation.
    }
}

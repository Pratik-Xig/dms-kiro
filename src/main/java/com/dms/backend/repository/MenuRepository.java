package com.dms.backend.repository;

import com.dms.backend.entity.Menu;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * Repository for {@link Menu} entities.
 */
public interface MenuRepository extends JpaRepository<Menu, Long> {

    /**
     * Returns all active menu items that are visible to the given role.
     *
     * <p>Used by {@code MenuServiceImpl.getMenusForRole} — result is cached
     * per role name in the {@code menus} Caffeine cache.
     */
    @Query("SELECT m FROM Menu m " +
           "JOIN m.menuRoleVisibilities mrv " +
           "JOIN mrv.role r " +
           "WHERE m.active = true " +
           "AND mrv.visible = true " +
           "AND r.name = :roleName " +
           "ORDER BY m.displayOrder ASC")
    List<Menu> findVisibleMenusForRole(@Param("roleName") String roleName);

    /** Returns all active menu items regardless of role. Used by Admin management. */
    List<Menu> findAllByActiveTrueOrderByDisplayOrderAsc();
}

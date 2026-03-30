package com.dms.backend.repository;

import com.dms.backend.entity.MenuRoleVisibility;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for {@link MenuRoleVisibility} entities.
 */
public interface MenuRoleVisibilityRepository extends JpaRepository<MenuRoleVisibility, Long> {

    /** Find the visibility record for a specific menu+role pair. */
    Optional<MenuRoleVisibility> findByMenuIdAndRoleId(Long menuId, Long roleId);

    /** Find all visibility records for a given role. Used when evicting cache for a role. */
    List<MenuRoleVisibility> findAllByRoleId(Long roleId);
}

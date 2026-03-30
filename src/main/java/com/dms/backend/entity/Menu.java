package com.dms.backend.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;
/**
 * Represents a navigation menu item whose visibility is controlled per role.
 *
 * <p>Menus are stored in the database and fetched dynamically after login.
 * The frontend renders only the menu items returned by the API for the
 * authenticated user's role — no hardcoded sidebar items in frontend code.
 *
 * <p>The {@code path} field references a pre-registered frontend route.
 * Admin may update visibility, display order, label, and active flag.
 * Admin may NOT set {@code path} to a value not in {@link com.dms.backend.enums.AllowedMenuPaths}.
 *
 * <p>Parent-child nesting is supported via the self-referencing {@code parentId}.
 */
@Entity
@Table(
    name = "menus",
    uniqueConstraints = @UniqueConstraint(name = "uq_menus_name", columnNames = "name")
)
@Getter
@Setter
@NoArgsConstructor
public class Menu {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Internal unique identifier. Not shown in UI. */
    @Column(nullable = false, unique = true, length = 100)
    private String name;

    /** Label shown in the UI sidebar. Configurable by Admin without code change. */
    @Column(name = "display_label", nullable = false, length = 100)
    private String displayLabel;

    /**
     * Frontend route path. Must match a pre-registered route in the frontend router.
     * Validated against {@link com.dms.backend.enums.AllowedMenuPaths} on write.
     */
    @Column(nullable = false, length = 200)
    private String path;

    /** Optional icon identifier (e.g., icon name from the UI library). */
    @Column(length = 100)
    private String icon;

    /**
     * Parent menu item ID for nested navigation.
     * Null for top-level items.
     */
    @Column(name = "parent_id")
    private Long parentId;

    /** Controls the order in which menu items appear in the sidebar. */
    @Column(name = "display_order", nullable = false)
    private Integer displayOrder = 0;

    /**
     * Whether this menu item is active.
     * Inactive items are excluded from the role-aware menu response.
     * Admin can toggle this without a code change.
     */
    @Column(nullable = false)
    private boolean active = true;

    /** Role visibility records for this menu item. */
    @OneToMany(mappedBy = "menu", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MenuRoleVisibility> menuRoleVisibilities = new ArrayList<>();
}

package com.dms.backend.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Join entity controlling whether a {@link Menu} item is visible to a {@link Role}.
 *
 * <p>One record exists per (menu, role) pair. Admin can toggle {@code visible}
 * without a code change. The {@code menus} Caffeine cache is evicted when
 * any record for a role is updated.
 */
@Entity
@Table(
    name = "menu_role_visibility",
    uniqueConstraints = @UniqueConstraint(
        name = "uq_menu_role_visibility",
        columnNames = {"menu_id", "role_id"}
    )
)
@Getter
@Setter
@NoArgsConstructor
public class MenuRoleVisibility {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "menu_id", nullable = false)
    private Menu menu;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "role_id", nullable = false)
    private Role role;

    /**
     * Whether this menu item is visible to the associated role.
     * Defaults to {@code true} — items are visible unless explicitly hidden.
     */
    @Column(nullable = false)
    private boolean visible = true;
}

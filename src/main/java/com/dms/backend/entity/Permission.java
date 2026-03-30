package com.dms.backend.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Granular permission record associating a role with a module and action.
 *
 * <p>Examples: role=DEALER, module=LEAD, action=READ
 *              role=EMPLOYEE, module=QUOTATION, action=CREATE
 *
 * <p>Permissions are seeded at startup and managed by Admin.
 * They are cached per role name in the {@code permissions} Caffeine cache
 * and evicted explicitly when modified.
 *
 * <p>The two-step authorization pattern uses these records:
 * <ul>
 *   <li>Step 1 (coarse): {@code PermissionService.hasPermission(role, module, action)}</li>
 *   <li>Step 2 (fine-grained): dealer isolation check in ServiceImpl — not here</li>
 * </ul>
 */
@Entity
@Table(
    name = "permissions",
    uniqueConstraints = @UniqueConstraint(
        name = "uq_permissions_role_module_action",
        columnNames = {"role_id", "module", "action"}
    )
)
@Getter
@Setter
@NoArgsConstructor
public class Permission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "role_id", nullable = false)
    private Role role;

    /** Module name, e.g. USER, DEALER, LEAD, BOOKING. */
    @Column(nullable = false, length = 50)
    private String module;

    /** Action name, e.g. CREATE, READ, UPDATE, DELETE, APPROVE. */
    @Column(nullable = false, length = 50)
    private String action;
}

package com.dms.backend.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Dynamic lookup/master-data record.
 *
 * <p>All dropdown values in the system (lead sources, statuses, document types,
 * cancellation reasons, etc.) are stored here and managed by Admin.
 * Frontend dropdowns fetch values from the API — no hardcoded dropdown options
 * in frontend code.
 *
 * <p>Results are cached per category in the {@code codeMaster} Caffeine cache
 * and evicted explicitly when entries are created, updated, or deactivated.
 */
@Entity
@Table(
    name = "code_master",
    uniqueConstraints = @UniqueConstraint(
        name = "uq_code_master_category_value",
        columnNames = {"category", "value"}
    ),
    indexes = @Index(name = "idx_code_master_category", columnList = "category")
)
@Getter
@Setter
@NoArgsConstructor
public class CodeMaster {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Category key (e.g., "LEAD_SOURCE", "BOOKING_STATUS").
     * Used as the cache key and the API lookup parameter.
     */
    @Column(nullable = false, length = 100)
    private String category;

    /** Human-readable label shown in the UI. */
    @Column(nullable = false, length = 200)
    private String label;

    /** Machine-readable value stored in records (e.g., "WALK_IN", "CONFIRMED"). */
    @Column(nullable = false, length = 100)
    private String value;

    /** Controls the order in which values appear in dropdowns. */
    @Column(name = "display_order", nullable = false)
    private Integer displayOrder = 0;

    /**
     * Whether this entry is active.
     * Inactive entries are excluded from dropdown results.
     * Admin can deactivate obsolete values without deleting them.
     */
    @Column(nullable = false)
    private boolean active = true;
}

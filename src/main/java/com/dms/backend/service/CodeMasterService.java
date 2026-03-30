package com.dms.backend.service;

import com.dms.backend.entity.CodeMaster;

import java.util.List;

/**
 * Contract for CodeMaster (dynamic lookup data) operations.
 *
 * <p>Results are cached per category in the {@code codeMaster} Caffeine cache.
 * Cache is evicted explicitly on any write and expires via TTL as a safety net.
 */
public interface CodeMasterService {

    /**
     * Returns all active {@link CodeMaster} entries for the given category,
     * ordered by display order.
     *
     * <p>Result is cached under the {@code codeMaster} cache keyed by {@code category}.
     *
     * @param category the category key (e.g., "LEAD_SOURCE")
     * @return ordered list of active entries
     */
    List<CodeMaster> getByCategory(String category);

    /**
     * Creates a new CodeMaster entry and evicts the cache for its category.
     *
     * @param category     the category key
     * @param label        human-readable label
     * @param value        machine-readable value
     * @param displayOrder display order in dropdowns
     * @return the created entry
     */
    CodeMaster create(String category, String label, String value, int displayOrder);

    /**
     * Updates the label and/or display order of an existing entry.
     * Evicts the cache for the affected category.
     *
     * @param id           the entry ID
     * @param label        new label (nullable — no change if null)
     * @param displayOrder new display order (nullable — no change if null)
     * @return the updated entry
     */
    CodeMaster update(Long id, String label, Integer displayOrder);

    /**
     * Deactivates a CodeMaster entry (sets {@code active = false}).
     * Evicts the cache for the affected category.
     *
     * @param id the entry ID
     */
    void deactivate(Long id);
}

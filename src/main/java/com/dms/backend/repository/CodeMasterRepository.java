package com.dms.backend.repository;

import com.dms.backend.entity.CodeMaster;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository for {@link CodeMaster} entities.
 */
public interface CodeMasterRepository extends JpaRepository<CodeMaster, Long> {

    /**
     * Returns all active entries for the given category, ordered by display order.
     * Used by {@code CodeMasterServiceImpl.getByCategory} — result is cached.
     */
    List<CodeMaster> findAllByCategoryAndActiveTrueOrderByDisplayOrderAsc(String category);
}

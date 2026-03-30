package com.dms.backend.service.impl;

import com.dms.backend.config.CacheConfig;
import com.dms.backend.entity.CodeMaster;
import com.dms.backend.exception.ResourceNotFoundException;
import com.dms.backend.repository.CodeMasterRepository;
import com.dms.backend.service.CodeMasterService;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Implementation of {@link CodeMasterService}.
 *
 * <p>Lookup results are cached per category in the {@code codeMaster} Caffeine cache.
 * Any write operation evicts the cache for the affected category so the next
 * read fetches fresh data from the DB.
 *
 * <p>This service is strictly lookup/configuration oriented.
 * It stores and retrieves label-value pairs for dropdowns.
 * No business rules, no workflow logic, no domain validation lives here.
 *
 * <p>Cache eviction uses {@link CacheManager} directly (not {@code @CacheEvict})
 * to avoid the Spring AOP self-call bypass issue in {@link #update} and
 * {@link #deactivate}. The {@code create} method uses {@code @Cacheable} on
 * {@link #getByCategory} which is always called externally through the proxy.
 */
@Service
@RequiredArgsConstructor
public class CodeMasterServiceImpl implements CodeMasterService {

    private final CodeMasterRepository codeMasterRepository;
    private final CacheManager cacheManager;

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = CacheConfig.CACHE_CODE_MASTER, key = "#category")
    public List<CodeMaster> getByCategory(String category) {
        return codeMasterRepository.findAllByCategoryAndActiveTrueOrderByDisplayOrderAsc(category);
    }

    @Override
    @Transactional
    public CodeMaster create(String category, String label, String value, int displayOrder) {
        CodeMaster entry = new CodeMaster();
        entry.setCategory(category);
        entry.setLabel(label);
        entry.setValue(value);
        entry.setDisplayOrder(displayOrder);
        entry.setActive(true);
        CodeMaster saved = codeMasterRepository.save(entry);
        evictCategoryCache(category);
        return saved;
    }

    @Override
    @Transactional
    public CodeMaster update(Long id, String label, Integer displayOrder) {
        CodeMaster entry = codeMasterRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("CodeMaster", id));

        if (label != null) {
            entry.setLabel(label);
        }
        if (displayOrder != null) {
            entry.setDisplayOrder(displayOrder);
        }

        CodeMaster saved = codeMasterRepository.save(entry);
        evictCategoryCache(saved.getCategory());
        return saved;
    }

    @Override
    @Transactional
    public void deactivate(Long id) {
        CodeMaster entry = codeMasterRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("CodeMaster", id));

        entry.setActive(false);
        codeMasterRepository.save(entry);
        evictCategoryCache(entry.getCategory());
    }

    /**
     * Directly evicts the {@code codeMaster} cache entry for the given category.
     * Uses {@link CacheManager} to bypass Spring AOP self-call limitations.
     */
    private void evictCategoryCache(String category) {
        var cache = cacheManager.getCache(CacheConfig.CACHE_CODE_MASTER);
        if (cache != null) {
            cache.evict(category);
        }
    }
}

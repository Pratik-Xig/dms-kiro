package com.dms.backend.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

/**
 * Caffeine-backed Spring Cache configuration.
 *
 * <p>Three named caches are registered, each with its own maximum size and TTL
 * read from {@link AppProperties}. Cache specs are tunable per environment
 * via {@code application-dev.yml} / {@code application-prod.yml} without code changes.
 *
 * <p>Named caches:
 * <ul>
 *   <li>{@code menus}       — role-aware menu visibility results (evicted on visibility update)</li>
 *   <li>{@code codeMaster}  — CodeMaster entries per category (evicted on write)</li>
 *   <li>{@code permissions} — permission set per role (evicted on permission change)</li>
 * </ul>
 *
 * <p>{@code setAllowNullValues(false)} prevents null results from being cached,
 * which would mask missing data as a cache hit.
 */
@Configuration
@EnableCaching
@RequiredArgsConstructor
public class CacheConfig {

    /** Cache name for role-aware menu visibility results. */
    public static final String CACHE_MENUS = "menus";

    /** Cache name for CodeMaster entries keyed by category. */
    public static final String CACHE_CODE_MASTER = "codeMaster";

    /** Cache name for permission sets keyed by role name. */
    public static final String CACHE_PERMISSIONS = "permissions";

    private final AppProperties appProperties;

    @Bean
    public CacheManager cacheManager() {
        CaffeineCacheManager manager = new CaffeineCacheManager();

        // Null values must never be cached — a null result means data is missing,
        // not that the lookup succeeded with an empty result.
        manager.setAllowNullValues(false);

        // Register each named cache with its own Caffeine spec.
        // Specs are read from AppProperties so they are tunable per environment.
        manager.registerCustomCache(
                CACHE_MENUS,
                buildCaffeine(appProperties.getCache().getMenus())
        );

        manager.registerCustomCache(
                CACHE_CODE_MASTER,
                buildCaffeine(appProperties.getCache().getCodeMaster())
        );

        manager.registerCustomCache(
                CACHE_PERMISSIONS,
                buildCaffeine(appProperties.getCache().getPermissions())
        );

        return manager;
    }

    /**
     * Builds a Caffeine cache from a {@link AppProperties.CacheSpec}.
     *
     * @param spec the cache specification (maxSize, ttlSeconds)
     * @return a configured Caffeine cache instance
     */
    private com.github.benmanes.caffeine.cache.Cache<Object, Object> buildCaffeine(
            AppProperties.CacheSpec spec) {
        return Caffeine.newBuilder()
                .maximumSize(spec.getMaxSize())
                .expireAfterWrite(spec.getTtlSeconds(), TimeUnit.SECONDS)
                .build();
    }
}

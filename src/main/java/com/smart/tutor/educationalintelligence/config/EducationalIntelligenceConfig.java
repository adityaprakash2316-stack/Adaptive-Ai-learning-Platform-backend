package com.smart.tutor.educationalintelligence.config;

import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Application-wide caching configuration, first introduced for Phase 5's read-heavy {@code
 * preview}/{@code summary} lookups (which recompute a profile from seven upstream engines on
 * every call) and now shared by other modules such as the frontend integration layer.
 *
 * <p>Uses {@link ConcurrentMapCacheManager}'s dynamic mode (no cache names pre-declared) rather
 * than a fixed name list: with a fixed list this would be the only {@link CacheManager} bean in
 * the application context, so any other module's {@code @Cacheable} cache name would fail with
 * "cannot find cache" at call time. Dynamic mode creates a cache region on first use for any name,
 * which keeps this the single, unqualified {@link CacheManager} bean for the whole app without
 * requiring every module to know every other module's cache names up front.
 */
@Configuration
@EnableCaching
public class EducationalIntelligenceConfig {

    public static final String PROFILE_CACHE = "educationalIntelligenceProfiles";

    @Bean
    public CacheManager educationalIntelligenceCacheManager() {
        return new ConcurrentMapCacheManager();
    }
}

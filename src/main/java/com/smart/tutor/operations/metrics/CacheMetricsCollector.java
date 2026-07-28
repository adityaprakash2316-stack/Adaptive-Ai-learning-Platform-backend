package com.smart.tutor.operations.metrics;

import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.concurrent.ConcurrentMapCache;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class CacheMetricsCollector {

    private final CacheManager cacheManager;

    public CacheMetricsCollector(CacheManager cacheManager) {
        this.cacheManager = cacheManager;
    }

    public Map<String, Integer> cacheSizes() {
        Map<String, Integer> sizes = new LinkedHashMap<>();
        for (String cacheName : cacheManager.getCacheNames()) {
            Cache cache = cacheManager.getCache(cacheName);
            if (cache instanceof ConcurrentMapCache concurrentMapCache) {
                sizes.put(cacheName, concurrentMapCache.getNativeCache().size());
            } else {
                sizes.put(cacheName, -1);
            }
        }
        return sizes;
    }
}

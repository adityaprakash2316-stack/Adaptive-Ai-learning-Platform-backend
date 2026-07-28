package com.smart.tutor.prediction;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Plain unit tests, no Spring context -- same style as
 * RuleBasedMasteryPolicyTest. Constructs PredictionCache directly
 * (its constructor takes a plain int, not a Spring-injected
 * property) so these run without a full application context.
 */
class PredictionCacheTest {

    private PredictionResponse dummyResponse() {
        PredictionResponse response = new PredictionResponse();
        response.setRequestId("r1");
        response.setModelVersion("v1");
        response.setMastery(0.5);
        return response;
    }

    @Test
    void missReturnsNullAndIncrementsMisses() {
        PredictionCache cache = new PredictionCache(10);
        assertNull(cache.get("missing-key"));
        assertEquals(1, cache.stats().misses());
        assertEquals(0, cache.stats().hits());
    }

    @Test
    void putThenGetReturnsSameResponse() {
        PredictionCache cache = new PredictionCache(10);
        String key = cache.buildKey("v1", Map.of("a", 0.1, "b", 0.2));
        PredictionResponse response = dummyResponse();
        cache.put(key, response);
        assertSame(response, cache.get(key));
        assertEquals(1, cache.stats().hits());
    }

    @Test
    void buildKeyIsOrderIndependent() {
        PredictionCache cache = new PredictionCache(10);
        String keyA = cache.buildKey("v1", Map.of("a", 0.1, "b", 0.2));
        String keyB = cache.buildKey("v1", Map.of("b", 0.2, "a", 0.1));
        assertEquals(keyA, keyB);
    }

    @Test
    void buildKeyDiffersByModelVersion() {
        PredictionCache cache = new PredictionCache(10);
        String keyV1 = cache.buildKey("v1", Map.of("a", 0.1));
        String keyV2 = cache.buildKey("v2", Map.of("a", 0.1));
        assertNotEquals(keyV1, keyV2);
    }

    @Test
    void evictsLeastRecentlyUsedWhenOverCapacity() {
        PredictionCache cache = new PredictionCache(2);
        cache.put("k1", dummyResponse());
        cache.put("k2", dummyResponse());
        cache.get("k1");           // k1 now most-recently-used
        cache.put("k3", dummyResponse()); // should evict k2

        assertNotNull(cache.get("k1"));
        assertNull(cache.get("k2"));
        assertNotNull(cache.get("k3"));
    }

    @Test
    void clearResetsStoreAndStats() {
        PredictionCache cache = new PredictionCache(10);
        cache.put("k1", dummyResponse());
        cache.get("k1");
        cache.clear();
        PredictionCache.CacheStats stats = cache.stats();
        assertEquals(0, stats.size());
        assertEquals(0, stats.hits());
        assertEquals(0, stats.misses());
    }
}

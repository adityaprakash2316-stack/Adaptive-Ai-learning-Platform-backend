package com.smart.tutor.decisioncontext;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Plain unit tests, no Spring context -- same style as PredictionCacheTest.
 * Constructs DecisionContextCache directly (its constructor takes a plain
 * int, not a Spring-injected property) so these run without a full
 * application context. Dummy DecisionContext instances are built via
 * DecisionContextFactory from a minimal RawMaterials rather than a mock,
 * since DecisionContext itself has no public constructor.
 */
class DecisionContextCacheTest {

    private final DecisionContextFactory factory = new DecisionContextFactory();

    private DecisionContext dummyContext(Long studentId) {
        RawMaterials raw = new RawMaterials(studentId, null, null, null, null,
                null, null, null, null, null, null);
        return factory.create(raw);
    }

    @Test
    void missReturnsNullAndIncrementsMisses() {
        DecisionContextCache cache = new DecisionContextCache(10);
        assertNull(cache.get("missing-key"));
        assertEquals(1, cache.stats().misses());
        assertEquals(0, cache.stats().hits());
    }

    @Test
    void putThenGetReturnsSameContext() {
        DecisionContextCache cache = new DecisionContextCache(10);
        String key = cache.buildKey(1L, 2L, "req-1");
        DecisionContext context = dummyContext(1L);
        cache.put(key, context);
        assertSame(context, cache.get(key));
        assertEquals(1, cache.stats().hits());
    }

    @Test
    void buildKeyIsStableForIdenticalInputs() {
        DecisionContextCache cache = new DecisionContextCache(10);
        String keyA = cache.buildKey(1L, 2L, "req-1");
        String keyB = cache.buildKey(1L, 2L, "req-1");
        assertEquals(keyA, keyB);
    }

    @Test
    void buildKeyDiffersByPredictionRequestId() {
        DecisionContextCache cache = new DecisionContextCache(10);
        String keyReq1 = cache.buildKey(1L, 2L, "req-1");
        String keyReq2 = cache.buildKey(1L, 2L, "req-2");
        assertNotEquals(keyReq1, keyReq2);
    }

    @Test
    void buildKeyDiffersByStudentOrSession() {
        DecisionContextCache cache = new DecisionContextCache(10);
        String keyStudent1 = cache.buildKey(1L, 2L, "req-1");
        String keyStudent2 = cache.buildKey(2L, 2L, "req-1");
        String keySession3 = cache.buildKey(1L, 3L, "req-1");
        assertNotEquals(keyStudent1, keyStudent2);
        assertNotEquals(keyStudent1, keySession3);
    }

    @Test
    void buildKeyHandlesNullSessionAndRequestId() {
        DecisionContextCache cache = new DecisionContextCache(10);
        String key = cache.buildKey(1L, null, null);
        assertNotNull(key);
        assertEquals(key, cache.buildKey(1L, null, null));
    }

    @Test
    void evictsLeastRecentlyUsedWhenOverCapacity() {
        DecisionContextCache cache = new DecisionContextCache(2);
        cache.put("k1", dummyContext(1L));
        cache.put("k2", dummyContext(2L));
        cache.get("k1");           // k1 now most-recently-used
        cache.put("k3", dummyContext(3L)); // should evict k2
        assertNotNull(cache.get("k1"));
        assertNull(cache.get("k2"));
        assertNotNull(cache.get("k3"));
    }

    @Test
    void clearResetsStoreAndStats() {
        DecisionContextCache cache = new DecisionContextCache(10);
        cache.put("k1", dummyContext(1L));
        cache.get("k1");
        cache.clear();
        DecisionContextCache.CacheStats stats = cache.stats();
        assertEquals(0, stats.size());
        assertEquals(0, stats.hits());
        assertEquals(0, stats.misses());
    }
}

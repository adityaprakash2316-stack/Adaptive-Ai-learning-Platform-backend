package com.smart.tutor.prediction;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Prediction Cache (Phase 3, Chapter 7).
 *
 * A second, independent cache layer on top of the Python service's own
 * ml-engine/prediction/PredictionCache.py -- not a duplicate for its
 * own sake. This one saves a network round-trip to Python entirely for
 * a repeated identical request within this JVM process (e.g.
 * PredictionService and a second caller both asking for the same
 * student's current prediction within the same request-handling
 * window); Python's cache only saves the model forward pass, not the
 * HTTP call itself. Layering both is a deliberate defense-in-depth
 * choice, not redundancy: this cache would still help even if Python's
 * were removed, and vice versa.
 *
 * Bounded LRU via LinkedHashMap's access-order mode + removeEldestEntry
 * override -- the same "bounded, no active TTL needed because a
 * changed feature vector changes the cache key" reasoning as the
 * Python PredictionCache (see that file's docstring); a synchronized
 * wrapper (not java.util.concurrent.ConcurrentHashMap) is used here
 * because LRU reordering-on-read requires a single lock around the
 * read-then-reorder sequence, which ConcurrentHashMap's per-bucket
 * locking doesn't give for free.
 */
@Component
public class PredictionCache {

    private final int maxSize;
    private final ReentrantLock lock = new ReentrantLock();
    private final LinkedHashMap<String, PredictionResponse> store;
    private long hits = 0;
    private long misses = 0;

    public PredictionCache(@Value("${ml.prediction.cache.max-size:500}") int maxSize) {
        this.maxSize = maxSize;
        // accessOrder=true turns get() into an implicit move-to-end,
        // matching Python PredictionCache's explicit move_to_end call.
        this.store = new LinkedHashMap<>(16, 0.75f, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<String, PredictionResponse> eldest) {
                return size() > PredictionCache.this.maxSize;
            }
        };
    }

    /** Same key derivation as Python's make_cache_key: sha-256 over
     * (modelVersion, sorted feature entries rounded to 6 decimals) --
     * sorted so key order in the incoming Map (never guaranteed for a
     * plain Map) doesn't produce two different keys for the same
     * logical feature set. */
    public String buildKey(String modelVersion, Map<String, Double> features) {
        TreeMap<String, Double> sorted = new TreeMap<>(features);
        StringBuilder sb = new StringBuilder(modelVersion).append('|');
        sorted.forEach((name, value) -> sb.append(name).append('=').append(String.format("%.6f", value)).append(','));
        return sha256(sb.toString());
    }

    public PredictionResponse get(String key) {
        lock.lock();
        try {
            PredictionResponse cached = store.get(key);
            if (cached == null) {
                misses++;
            } else {
                hits++;
            }
            return cached;
        } finally {
            lock.unlock();
        }
    }

    public void put(String key, PredictionResponse response) {
        lock.lock();
        try {
            store.put(key, response);
        } finally {
            lock.unlock();
        }
    }

    public void clear() {
        lock.lock();
        try {
            store.clear();
            hits = 0;
            misses = 0;
        } finally {
            lock.unlock();
        }
    }

    public CacheStats stats() {
        lock.lock();
        try {
            return new CacheStats(store.size(), maxSize, hits, misses);
        } finally {
            lock.unlock();
        }
    }

    public record CacheStats(int size, int maxSize, long hits, long misses) {
        public double hitRate() {
            long total = hits + misses;
            return total == 0 ? 0.0 : (double) hits / total;
        }
    }

    private static String sha256(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes());
            StringBuilder hex = new StringBuilder();
            for (byte b : hash) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            // SHA-256 is guaranteed available on every standard JVM --
            // this can't realistically happen, but the checked
            // exception still needs somewhere to go.
            throw new IllegalStateException("SHA-256 unavailable", e);
        }
    }
}

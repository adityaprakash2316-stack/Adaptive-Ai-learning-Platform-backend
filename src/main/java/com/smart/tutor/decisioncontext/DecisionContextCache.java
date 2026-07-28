package com.smart.tutor.decisioncontext;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Decision Context Cache (Chapter 9A).
 *
 * "Cache recently generated DecisionContext objects. Avoid rebuilding
 * identical contexts during the same tutoring session." Mirrors
 * {@code prediction/PredictionCache.java} exactly -- same bounded LRU
 * via LinkedHashMap's access-order mode + removeEldestEntry override,
 * same single-lock reasoning (LRU reordering-on-read needs one lock
 * around read-then-reorder; see PredictionCache's javadoc for why that
 * rules out ConcurrentHashMap here), same CacheStats-style record.
 *
 * Keyed by (studentId, sessionId, predictionRequestId) rather than a
 * hash of the whole DecisionContext -- the prediction's requestId is
 * already the thing that changes whenever the underlying inputs
 * meaningfully change for a given student/session (a fresh prediction
 * means fresh features, which is the same "changed feature vector
 * changes the cache key" reasoning PredictionCache itself relies on to
 * avoid needing an active TTL). Two calls for the same student/session
 * with the same already-computed PredictionResponse therefore hit the
 * same DecisionContext instead of re-running
 * Builder -&gt; Assembler -&gt; Factory.
 */
@Component
public class DecisionContextCache {

    private final int maxSize;
    private final ReentrantLock lock = new ReentrantLock();
    private final LinkedHashMap<String, DecisionContext> store;
    private long hits = 0;
    private long misses = 0;

    public DecisionContextCache(@Value("${decision.cache-max-size:200}") int maxSize) {
        this.maxSize = maxSize;
        // accessOrder=true turns get() into an implicit move-to-end, same as PredictionCache.
        this.store = new LinkedHashMap<>(16, 0.75f, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<String, DecisionContext> eldest) {
                return size() > DecisionContextCache.this.maxSize;
            }
        };
    }

    /** Key derivation: sha-256 over (studentId, sessionId, predictionRequestId). A null
     * sessionId or predictionRequestId is represented explicitly rather than skipped, so
     * "no session" and "no prediction id yet" each still produce a stable, distinct key. */
    public String buildKey(Long studentId, Long sessionId, String predictionRequestId) {
        String raw = "student=" + studentId + "|session=" + sessionId
                + "|predictionRequestId=" + (predictionRequestId == null ? "none" : predictionRequestId);
        return sha256(raw);
    }

    public DecisionContext get(String key) {
        lock.lock();
        try {
            DecisionContext cached = store.get(key);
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

    public void put(String key, DecisionContext context) {
        lock.lock();
        try {
            store.put(key, context);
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
            // SHA-256 is guaranteed available on every standard JVM -- this can't
            // realistically happen, but the checked exception still needs somewhere to go.
            throw new IllegalStateException("SHA-256 unavailable", e);
        }
    }
}

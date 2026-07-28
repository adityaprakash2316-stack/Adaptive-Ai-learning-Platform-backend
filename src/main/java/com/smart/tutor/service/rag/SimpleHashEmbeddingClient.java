package com.smart.tutor.service.rag;

import org.springframework.stereotype.Component;

import java.util.Locale;

/**
 * PLACEHOLDER implementation: hashes words into a fixed-size bag-of-words
 * vector. This lets the ingestion -> retrieval -> prompt pipeline run and be
 * demoed without an external embeddings API key, but retrieval quality will
 * be mediocre (no real semantic understanding). Before relying on RAG for
 * real answers, implement a second EmbeddingClient backed by a real
 * embedding model and wire it in instead (see EmbeddingClient javadoc).
 */
@Component
public class SimpleHashEmbeddingClient implements EmbeddingClient {

    private static final int DIMENSIONS = 256;

    @Override
    public float[] embed(String text) {
        float[] vector = new float[DIMENSIONS];
        if (text == null || text.isBlank()) return vector;

        String[] words = text.toLowerCase(Locale.ROOT).split("\\W+");
        for (String word : words) {
            if (word.isBlank()) continue;
            int bucket = Math.floorMod(word.hashCode(), DIMENSIONS);
            vector[bucket] += 1.0f;
        }
        normalize(vector);
        return vector;
    }

    @Override
    public int dimensions() {
        return DIMENSIONS;
    }

    private void normalize(float[] vector) {
        double sumSquares = 0.0;
        for (float v : vector) sumSquares += v * v;
        double norm = Math.sqrt(sumSquares);
        if (norm == 0.0) return;
        for (int i = 0; i < vector.length; i++) {
            vector[i] = (float) (vector[i] / norm);
        }
    }
}

package com.smart.tutor.service.rag;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smart.tutor.model.DocumentChunk;
import com.smart.tutor.repository.DocumentChunkRepository;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

/**
 * Computes cosine similarity in application memory against all stored
 * chunks. Fine for a few thousand chunks (typical single-course MVP scope).
 * Beyond that, replace this with a real vector DB (pgvector, Pinecone,
 * Weaviate, ...) behind the same public method signature.
 */
@Service
public class VectorStoreService {

    private final DocumentChunkRepository chunkRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public VectorStoreService(DocumentChunkRepository chunkRepository) {
        this.chunkRepository = chunkRepository;
    }

    public List<DocumentChunk> findTopK(float[] queryEmbedding, int topK, Long conceptIdFilter) {
        List<DocumentChunk> candidates = conceptIdFilter != null
                ? chunkRepository.findByConceptId(conceptIdFilter)
                : chunkRepository.findAll();

        return candidates.stream()
                .sorted(Comparator.comparingDouble((DocumentChunk c) -> -cosineSimilarity(queryEmbedding, parse(c.getEmbeddingJson()))))
                .limit(topK)
                .toList();
    }

    private double cosineSimilarity(float[] a, float[] b) {
        if (a.length != b.length) return -1.0;
        double dot = 0, normA = 0, normB = 0;
        for (int i = 0; i < a.length; i++) {
            dot += a[i] * b[i];
            normA += a[i] * a[i];
            normB += b[i] * b[i];
        }
        if (normA == 0 || normB == 0) return 0.0;
        return dot / (Math.sqrt(normA) * Math.sqrt(normB));
    }

    private float[] parse(String json) {
        try {
            return objectMapper.readValue(json, float[].class);
        } catch (Exception e) {
            return new float[0];
        }
    }
}

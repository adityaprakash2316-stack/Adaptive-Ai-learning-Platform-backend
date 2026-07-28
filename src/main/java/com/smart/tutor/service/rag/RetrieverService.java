package com.smart.tutor.service.rag;

import com.smart.tutor.model.DocumentChunk;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RetrieverService {

    private final EmbeddingClient embeddingClient;
    private final VectorStoreService vectorStoreService;

    public RetrieverService(EmbeddingClient embeddingClient, VectorStoreService vectorStoreService) {
        this.embeddingClient = embeddingClient;
        this.vectorStoreService = vectorStoreService;
    }

    /** Returns raw chunk text for the top-K most relevant chunks to splice into a prompt. */
    public List<String> retrieveContext(String query, int topK, Long conceptIdFilter) {
        float[] queryEmbedding = embeddingClient.embed(query);
        return vectorStoreService.findTopK(queryEmbedding, topK, conceptIdFilter).stream()
                .map(DocumentChunk::getContent)
                .toList();
    }
}

package com.smart.tutor.service.rag;

/**
 * Groq does not currently serve an embeddings endpoint, so this interface
 * exists to decouple the rest of the RAG pipeline from whichever embedding
 * provider you plug in (OpenAI text-embedding-3-small, Cohere, a local
 * sentence-transformers model, etc.). Swap the @Primary bean without
 * touching VectorStoreService, RagIngestionService, or RetrieverService.
 */
public interface EmbeddingClient {
    float[] embed(String text);
    int dimensions();
}

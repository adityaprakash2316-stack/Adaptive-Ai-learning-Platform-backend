package com.smart.tutor.service.rag;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smart.tutor.model.DocumentChunk;
import com.smart.tutor.repository.DocumentChunkRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class RagIngestionService {

    private static final int CHUNK_SIZE_CHARS = 800;
    private static final int CHUNK_OVERLAP_CHARS = 100;

    private final DocumentChunkRepository chunkRepository;
    private final EmbeddingClient embeddingClient;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public RagIngestionService(DocumentChunkRepository chunkRepository, EmbeddingClient embeddingClient) {
        this.chunkRepository = chunkRepository;
        this.embeddingClient = embeddingClient;
    }

    /** PDF -> chunking -> embedding -> storage. Call this after extracting raw text from a PDF/notes file. */
    public List<DocumentChunk> ingest(String sourceName, String fullText, Long conceptId) {
        List<String> chunks = chunkText(fullText);
        List<DocumentChunk> saved = new ArrayList<>();

        for (int i = 0; i < chunks.size(); i++) {
            String text = chunks.get(i);
            float[] embedding = embeddingClient.embed(text);

            DocumentChunk chunk = new DocumentChunk();
            chunk.setSourceName(sourceName);
            chunk.setChunkIndex(i);
            chunk.setContent(text);
            chunk.setConceptId(conceptId);
            chunk.setEmbeddingJson(toJson(embedding));
            saved.add(chunkRepository.save(chunk));
        }
        return saved;
    }

    private List<String> chunkText(String text) {
        List<String> chunks = new ArrayList<>();
        if (text == null || text.isBlank()) return chunks;

        int start = 0;
        while (start < text.length()) {
            int end = Math.min(start + CHUNK_SIZE_CHARS, text.length());
            chunks.add(text.substring(start, end));
            if (end == text.length()) break;
            start = end - CHUNK_OVERLAP_CHARS;
        }
        return chunks;
    }

    private String toJson(float[] embedding) {
        try {
            return objectMapper.writeValueAsString(embedding);
        } catch (Exception e) {
            return "[]";
        }
    }
}

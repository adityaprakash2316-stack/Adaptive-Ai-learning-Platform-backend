package com.smart.tutor.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "document_chunks")
public class DocumentChunk {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "source_name", nullable = false)
    private String sourceName; // e.g. "lecture_notes_recursion.pdf"

    @Column(name = "chunk_index", nullable = false)
    private Integer chunkIndex;

    @Column(nullable = false, length = 4000)
    private String content;

    // JSON-encoded float array. A real deployment would use a proper vector
    // column (pgvector, etc.) -- this is a functional MVP substitute that
    // needs no extra infra to run.
    @Column(name = "embedding_json", nullable = false, length = 8000)
    private String embeddingJson;

    // optional: tie a chunk to a concept for scoped retrieval
    @Column(name = "concept_id")
    private Long conceptId;

    @Column(nullable = false)
    private LocalDateTime ingestedAt = LocalDateTime.now();

    public DocumentChunk() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getSourceName() { return sourceName; }
    public void setSourceName(String sourceName) { this.sourceName = sourceName; }

    public Integer getChunkIndex() { return chunkIndex; }
    public void setChunkIndex(Integer chunkIndex) { this.chunkIndex = chunkIndex; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getEmbeddingJson() { return embeddingJson; }
    public void setEmbeddingJson(String embeddingJson) { this.embeddingJson = embeddingJson; }

    public Long getConceptId() { return conceptId; }
    public void setConceptId(Long conceptId) { this.conceptId = conceptId; }

    public LocalDateTime getIngestedAt() { return ingestedAt; }
    public void setIngestedAt(LocalDateTime ingestedAt) { this.ingestedAt = ingestedAt; }
}

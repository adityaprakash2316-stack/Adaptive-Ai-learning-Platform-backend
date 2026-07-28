package com.smart.tutor.dto;

import jakarta.validation.constraints.NotBlank;

public class RagIngestRequest {

    @NotBlank
    private String sourceName;

    @NotBlank
    private String text;

    private Long conceptId; // optional -- scopes retrieval to one concept

    public RagIngestRequest() {}

    public String getSourceName() { return sourceName; }
    public void setSourceName(String sourceName) { this.sourceName = sourceName; }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }

    public Long getConceptId() { return conceptId; }
    public void setConceptId(Long conceptId) { this.conceptId = conceptId; }
}

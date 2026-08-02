package com.smart.tutor.dto;

import java.util.List;

/**
 * Wrapper around a bare List<GeneratedTopicDraft> -- LlmGateway#getStructuredResponse
 * needs a concrete Class<T> to deserialize into (see DocumentUploadService's
 * GeneratedDocumentStructure for the same reason a plain List isn't used
 * directly there either).
 */
public class GeneratedTopicList {
    private List<GeneratedTopicDraft> topics;

    public GeneratedTopicList() {}

    public GeneratedTopicList(List<GeneratedTopicDraft> topics) {
        this.topics = topics;
    }

    public List<GeneratedTopicDraft> getTopics() { return topics; }
    public void setTopics(List<GeneratedTopicDraft> topics) { this.topics = topics; }
}
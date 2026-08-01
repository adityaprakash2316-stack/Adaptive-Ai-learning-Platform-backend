package com.smart.tutor.dto;

import java.util.List;

public class GeneratedChapterDraft {
    private String name;
    private String description;
    private List<GeneratedTopicDraft> topics;

    public GeneratedChapterDraft() {}

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public List<GeneratedTopicDraft> getTopics() { return topics; }
    public void setTopics(List<GeneratedTopicDraft> topics) { this.topics = topics; }
}
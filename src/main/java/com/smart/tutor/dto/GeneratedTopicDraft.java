package com.smart.tutor.dto;

public class GeneratedTopicDraft {
    private String name;
    private String description;
    private String difficulty; // EASY, MEDIUM, HARD -- normalized by DocumentUploadService.normalizeDifficulty

    public GeneratedTopicDraft() {}

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }
}
package com.smart.tutor.dto;

import com.smart.tutor.model.Topic;

public class TopicSummaryDTO {
    private Long id;
    private Long chapterId;
    private String name;
    private String description;
    private String difficulty;
    private String source; // SEMESTER_CHAPTER, UPLOADED_MATERIAL (frontend also allows FREE_TEXT, CUSTOM_ROADMAP for other modes)

    public TopicSummaryDTO() {}

    public static TopicSummaryDTO from(Topic topic) {
        TopicSummaryDTO dto = new TopicSummaryDTO();
        dto.id = topic.getId();
        dto.chapterId = topic.getChapterId();
        dto.name = topic.getName();
        dto.description = topic.getDescription();
        dto.difficulty = topic.getDifficulty();
        // Topic.Source only distinguishes MANUAL vs UPLOADED_MATERIAL; MANUAL means
        // "reached via subject -> chapter -> topic browsing", i.e. SEMESTER_CHAPTER
        // from the frontend's point of view.
        dto.source = topic.getSource() == Topic.Source.UPLOADED_MATERIAL ? "UPLOADED_MATERIAL" : "SEMESTER_CHAPTER";
        return dto;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getChapterId() { return chapterId; }
    public void setChapterId(Long chapterId) { this.chapterId = chapterId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }

    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
}
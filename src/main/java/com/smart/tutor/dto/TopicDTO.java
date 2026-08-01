package com.smart.tutor.dto;

import com.smart.tutor.model.Topic;

public class TopicDTO {
    private Long id;
    private String name;
    private String description;
    private String difficulty;

    public TopicDTO() {}

    public static TopicDTO from(Topic topic) {
        TopicDTO dto = new TopicDTO();
        dto.id = topic.getId();
        dto.name = topic.getName();
        dto.description = topic.getDescription();
        dto.difficulty = topic.getDifficulty();
        return dto;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }
}
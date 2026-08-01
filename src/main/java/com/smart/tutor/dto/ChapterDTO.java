package com.smart.tutor.dto;

import com.smart.tutor.model.Chapter;

import java.util.List;

public class ChapterDTO {
    private Long id;
    private String name;
    private String description;
    private List<TopicDTO> topics; // populated only where the caller explicitly loads topics

    public ChapterDTO() {}

    public static ChapterDTO from(Chapter chapter) {
        ChapterDTO dto = new ChapterDTO();
        dto.id = chapter.getId();
        dto.name = chapter.getName();
        dto.description = chapter.getDescription();
        return dto;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public List<TopicDTO> getTopics() { return topics; }
    public void setTopics(List<TopicDTO> topics) { this.topics = topics; }
}
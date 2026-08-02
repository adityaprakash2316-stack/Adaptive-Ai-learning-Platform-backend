package com.smart.tutor.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public class CreateRoadmapRequest {

    @NotNull
    private Long studentId;

    @NotBlank
    private String title;

    @NotEmpty
    private List<String> topicNames;

    public CreateRoadmapRequest() {}

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public List<String> getTopicNames() { return topicNames; }
    public void setTopicNames(List<String> topicNames) { this.topicNames = topicNames; }
}
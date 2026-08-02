package com.smart.tutor.dto;

import com.smart.tutor.model.CustomRoadmap;

import java.util.List;

public class CustomRoadmapDTO {
    private Long id;
    private Long studentId;
    private String title;
    private List<RoadmapNodeSummaryDTO> nodes;

    public CustomRoadmapDTO() {}

    public static CustomRoadmapDTO from(CustomRoadmap roadmap, List<RoadmapNodeSummaryDTO> nodes) {
        CustomRoadmapDTO dto = new CustomRoadmapDTO();
        dto.id = roadmap.getId();
        dto.studentId = roadmap.getStudentId();
        dto.title = roadmap.getTitle();
        dto.nodes = nodes;
        return dto;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public List<RoadmapNodeSummaryDTO> getNodes() { return nodes; }
    public void setNodes(List<RoadmapNodeSummaryDTO> nodes) { this.nodes = nodes; }
}
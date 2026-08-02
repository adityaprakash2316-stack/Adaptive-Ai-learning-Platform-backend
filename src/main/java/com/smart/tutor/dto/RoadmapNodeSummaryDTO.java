package com.smart.tutor.dto;

import com.smart.tutor.model.RoadmapNode;

public class RoadmapNodeSummaryDTO {
    private Long id;
    private String topicName;
    private Long conceptId;
    private Integer position;
    private String status;

    public RoadmapNodeSummaryDTO() {}

    public static RoadmapNodeSummaryDTO from(RoadmapNode node) {
        RoadmapNodeSummaryDTO dto = new RoadmapNodeSummaryDTO();
        dto.id = node.getId();
        dto.topicName = node.getTopicName();
        dto.conceptId = node.getConceptId();
        dto.position = node.getPosition();
        dto.status = node.getStatus().name();
        return dto;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTopicName() { return topicName; }
    public void setTopicName(String topicName) { this.topicName = topicName; }

    public Long getConceptId() { return conceptId; }
    public void setConceptId(Long conceptId) { this.conceptId = conceptId; }

    public Integer getPosition() { return position; }
    public void setPosition(Integer position) { this.position = position; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
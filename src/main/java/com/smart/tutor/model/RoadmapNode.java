package com.smart.tutor.model;

import jakarta.persistence.*;

/**
 * Learning Planner Mode 4: Custom Roadmap. A single topic within a
 * CustomRoadmap. conceptId stays null until the node is first launched
 * into tutoring (LearningRoadmapService.launchNode), the same lazy
 * Topic -> Concept pattern used by SemesterLearningService.
 */
@Entity
@Table(name = "roadmap_nodes")
public class RoadmapNode {

    public enum Status { NOT_STARTED, IN_PROGRESS, COMPLETED }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "roadmap_id", nullable = false)
    private Long roadmapId;

    @Column(name = "topic_name", nullable = false)
    private String topicName;

    @Column(name = "concept_id")
    private Long conceptId;

    @Column(nullable = false)
    private Integer position;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status;

    public RoadmapNode() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getRoadmapId() { return roadmapId; }
    public void setRoadmapId(Long roadmapId) { this.roadmapId = roadmapId; }

    public String getTopicName() { return topicName; }
    public void setTopicName(String topicName) { this.topicName = topicName; }

    public Long getConceptId() { return conceptId; }
    public void setConceptId(Long conceptId) { this.conceptId = conceptId; }

    public Integer getPosition() { return position; }
    public void setPosition(Integer position) { this.position = position; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
}
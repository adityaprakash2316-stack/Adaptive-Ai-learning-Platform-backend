package com.smart.tutor.dto;

import java.util.List;

public class KnowledgeGraphDTO {
    private List<Node> nodes;
    private List<Edge> edges;

    public KnowledgeGraphDTO(List<Node> nodes, List<Edge> edges) {
        this.nodes = nodes;
        this.edges = edges;
    }

    public List<Node> getNodes() { return nodes; }
    public List<Edge> getEdges() { return edges; }

    public static class Node {
        private Long id;
        private String name;
        private String subject;
        private double masteryScore; // this student's mastery, 0.0 if never attempted

        public Node(Long id, String name, String subject, double masteryScore) {
            this.id = id;
            this.name = name;
            this.subject = subject;
            this.masteryScore = masteryScore;
        }

        public Long getId() { return id; }
        public String getName() { return name; }
        public String getSubject() { return subject; }
        public double getMasteryScore() { return masteryScore; }
    }

    public static class Edge {
        private Long conceptId;      // depends on...
        private Long prerequisiteId; // ...this

        public Edge(Long conceptId, Long prerequisiteId) {
            this.conceptId = conceptId;
            this.prerequisiteId = prerequisiteId;
        }

        public Long getConceptId() { return conceptId; }
        public Long getPrerequisiteId() { return prerequisiteId; }
    }
}
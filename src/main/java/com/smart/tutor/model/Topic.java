package com.smart.tutor.model;

import jakarta.persistence.*;

@Entity
@Table(name = "topics")
public class Topic {

    public enum Source { MANUAL, UPLOADED_MATERIAL }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "chapter_id", nullable = false)
    private Long chapterId;

    @Column(nullable = false)
    private String name;

    @Column(length = 2000)
    private String description;

    @Column(nullable = false)
    private String difficulty; // EASY, MEDIUM, HARD -- same convention as Concept.difficulty

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Source source;

    public Topic() {}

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

    public Source getSource() { return source; }
    public void setSource(Source source) { this.source = source; }
}
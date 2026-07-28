package com.smart.tutor.model;

import jakarta.persistence.*;

@Entity
@Table(name = "concepts")
public class Concept {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name; // e.g. "recursion"

    @Column(length = 2000)
    private String description;

    @Column(nullable = false)
    private String difficulty; // EASY, MEDIUM, HARD

    @Column(name = "common_misconception", length = 2000)
    private String commonMisconception;

    @Column(nullable = false)
    private String subject; // e.g. "calculus", "programming"

    public Concept() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }

    public String getCommonMisconception() { return commonMisconception; }
    public void setCommonMisconception(String commonMisconception) { this.commonMisconception = commonMisconception; }

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
}

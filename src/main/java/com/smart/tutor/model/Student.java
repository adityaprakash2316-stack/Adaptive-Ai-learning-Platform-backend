package com.smart.tutor.model;

import jakarta.persistence.*;

@Entity
@Table(name = "students")
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(name = "learning_style")
    private String learningStyle; // VISUAL, CODING, THEORY

    @Column(name = "preferred_language")
    private String preferredLanguage; // e.g. "Python", "Java" -- for coding examples

    @Column(name = "favorite_example_domain")
    private String favoriteExampleDomain; // e.g. "sports", "cooking", "video games"

    public Student() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getLearningStyle() { return learningStyle; }
    public void setLearningStyle(String learningStyle) { this.learningStyle = learningStyle; }

    public String getPreferredLanguage() { return preferredLanguage; }
    public void setPreferredLanguage(String preferredLanguage) { this.preferredLanguage = preferredLanguage; }

    public String getFavoriteExampleDomain() { return favoriteExampleDomain; }
    public void setFavoriteExampleDomain(String favoriteExampleDomain) { this.favoriteExampleDomain = favoriteExampleDomain; }
}

package com.smart.tutor.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

/**
 * Conversation Template (Chapter 10B -- Conversation Engine).
 *
 * <p>Durable, editable wording source for one {@code ConversationMessageType} -- what lets
 * "adaptive wording" (chapter brief's CONVERSATION FEATURES section) be a content change instead
 * of a code change. {@code ConversationManager} reads the active template for a given {@code
 * messageType} and substitutes placeholders ({@code {objective}}, {@code {description}}, {@code
 * {studentMessage}}) with the structural fields already sitting on {@code ConversationContext} --
 * never with anything derived from reasoning, diagnosis, or strategy selection.
 *
 * <p>Mutable JPA entity with a no-arg constructor and setters, distinct from the immutable domain
 * records ({@code ConversationResponse}, {@code ConversationState}, etc.) in this package --
 * mirrors {@code TutorAudit}/{@code TutorHistory}'s own entity shape from Chapter 10A. Placed in
 * {@code com.smart.tutor.model} (with its repository in {@code com.smart.tutor.repository}),
 * matching where every other JPA entity in this codebase lives, rather than the flat {@code
 * conversation/} layout the chapter brief's CREATE PACKAGE section lists -- the same deliberate
 * deviation Chapter 10A's own implementation made for {@code TutorHistory}/{@code TutorAudit}.
 */
@Entity
@Table(name = "conversation_template")
public class ConversationTemplate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "message_type", nullable = false)
    private String messageType;

    @Column(name = "template_key", nullable = false)
    private String templateKey;

    @Lob
    @Column(name = "template_text", nullable = false, columnDefinition = "LONGTEXT")
    private String templateText;

    @Column(name = "active", nullable = false)
    private boolean active = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public ConversationTemplate() {
    }

    @PrePersist
    void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        if (createdAt == null) {
            createdAt = now;
        }
        updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getMessageType() {
        return messageType;
    }

    public void setMessageType(String messageType) {
        this.messageType = messageType;
    }

    public String getTemplateKey() {
        return templateKey;
    }

    public void setTemplateKey(String templateKey) {
        this.templateKey = templateKey;
    }

    public String getTemplateText() {
        return templateText;
    }

    public void setTemplateText(String templateText) {
        this.templateText = templateText;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
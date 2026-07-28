package com.smart.tutor.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "tutoring_messages")
public class TutoringMessage {

    public enum Role { STUDENT, AI }

    public enum Intent {
        SHORTCUT_SEEKING,
        GENUINE_CONFUSION,
        CHECKING_WORK,
        ON_TRACK,
        NOT_APPLICABLE // used for AI messages
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "session_id", nullable = false)
    private Long sessionId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @Column(nullable = false, length = 4000)
    private String message;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Intent intent = Intent.NOT_APPLICABLE;

    // Populated on AI messages when the agent detects a misconception.
    // Feeds long-term student memory (StudentContextService).
    @Column(length = 2000)
    private String misconception;

    @Column(nullable = false)
    private LocalDateTime timestamp = LocalDateTime.now();

    public TutoringMessage() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getSessionId() { return sessionId; }
    public void setSessionId(Long sessionId) { this.sessionId = sessionId; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public Intent getIntent() { return intent; }
    public void setIntent(Intent intent) { this.intent = intent; }

    public String getMisconception() { return misconception; }
    public void setMisconception(String misconception) { this.misconception = misconception; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
}

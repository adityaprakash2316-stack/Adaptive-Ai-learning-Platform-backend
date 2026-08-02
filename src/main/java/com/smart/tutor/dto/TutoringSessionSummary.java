package com.smart.tutor.dto;

import java.time.LocalDateTime;

/**
 * One row in the "previous conversations" list -- what the dashboard and the
 * AI tutor sidebar need to render a resumable session without pulling every
 * message. Built by {@code TutoringService#listSessionsForStudent}, which
 * joins {@code TutoringSession} (status/concept) with the most recent
 * {@code TutoringMessage} (preview/updatedAt/count) per session.
 */
public class TutoringSessionSummary {

    private Long sessionId;
    private Long conceptId;
    private String conceptName;
    private String status;          // ACTIVE, VERIFYING, MASTERED, SURFACE_ONLY, STILL_CONFUSED
    private String lastMessagePreview;
    private int messageCount;
    private LocalDateTime updatedAt;

    public TutoringSessionSummary() {}

    public TutoringSessionSummary(Long sessionId, Long conceptId, String conceptName, String status,
                                   String lastMessagePreview, int messageCount, LocalDateTime updatedAt) {
        this.sessionId = sessionId;
        this.conceptId = conceptId;
        this.conceptName = conceptName;
        this.status = status;
        this.lastMessagePreview = lastMessagePreview;
        this.messageCount = messageCount;
        this.updatedAt = updatedAt;
    }

    public Long getSessionId() { return sessionId; }
    public void setSessionId(Long sessionId) { this.sessionId = sessionId; }

    public Long getConceptId() { return conceptId; }
    public void setConceptId(Long conceptId) { this.conceptId = conceptId; }

    public String getConceptName() { return conceptName; }
    public void setConceptName(String conceptName) { this.conceptName = conceptName; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getLastMessagePreview() { return lastMessagePreview; }
    public void setLastMessagePreview(String lastMessagePreview) { this.lastMessagePreview = lastMessagePreview; }

    public int getMessageCount() { return messageCount; }
    public void setMessageCount(int messageCount) { this.messageCount = messageCount; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
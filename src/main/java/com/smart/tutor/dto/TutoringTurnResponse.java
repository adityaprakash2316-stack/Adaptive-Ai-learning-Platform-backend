package com.smart.tutor.dto;

import java.util.List;

public class TutoringTurnResponse {

    private Long sessionId;
    private String aiMessage;
    private String sessionStatus;   // ACTIVE, VERIFYING, MASTERED, SURFACE_ONLY, STILL_CONFUSED
    private Integer hintLevel;
    private Integer attemptCount;
    private String classifiedIntent;
    private String misconception;
    private Double confidence;
    private Boolean cheatingFlagged;
    private List<String> cheatingReasons;

    // Optional visual aid attached to this turn -- see
    // TutoringService#attachVisualAid and ImageLookupService. Null on most
    // turns; only populated when the LLM asked for one (imageQuery) AND a
    // usable image was actually found.
    private String imageUrl;
    private String imageAlt;
    private String imageAttributionUrl;

    public TutoringTurnResponse() {}

    public Long getSessionId() { return sessionId; }
    public void setSessionId(Long sessionId) { this.sessionId = sessionId; }

    public String getAiMessage() { return aiMessage; }
    public void setAiMessage(String aiMessage) { this.aiMessage = aiMessage; }

    public String getSessionStatus() { return sessionStatus; }
    public void setSessionStatus(String sessionStatus) { this.sessionStatus = sessionStatus; }

    public Integer getHintLevel() { return hintLevel; }
    public void setHintLevel(Integer hintLevel) { this.hintLevel = hintLevel; }

    public Integer getAttemptCount() { return attemptCount; }
    public void setAttemptCount(Integer attemptCount) { this.attemptCount = attemptCount; }

    public String getClassifiedIntent() { return classifiedIntent; }
    public void setClassifiedIntent(String classifiedIntent) { this.classifiedIntent = classifiedIntent; }

    public String getMisconception() { return misconception; }
    public void setMisconception(String misconception) { this.misconception = misconception; }

    public Double getConfidence() { return confidence; }
    public void setConfidence(Double confidence) { this.confidence = confidence; }

    public Boolean getCheatingFlagged() { return cheatingFlagged; }
    public void setCheatingFlagged(Boolean cheatingFlagged) { this.cheatingFlagged = cheatingFlagged; }

    public List<String> getCheatingReasons() { return cheatingReasons; }
    public void setCheatingReasons(List<String> cheatingReasons) { this.cheatingReasons = cheatingReasons; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getImageAlt() { return imageAlt; }
    public void setImageAlt(String imageAlt) { this.imageAlt = imageAlt; }

    public String getImageAttributionUrl() { return imageAttributionUrl; }
    public void setImageAttributionUrl(String imageAttributionUrl) { this.imageAttributionUrl = imageAttributionUrl; }
}
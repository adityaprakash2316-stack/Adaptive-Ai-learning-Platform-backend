package com.smart.tutor.dto;

import java.time.LocalDateTime;
import java.util.Map;

public class FeatureStoreDTO {

    private Long id;
    private Long studentId;
    private Long sessionId;
    private Long behaviorId;
    private String featureVersion;
    private Map<String, Double> featureVector;
    private Double qualityScore;
    private Integer featureCount;
    private LocalDateTime createdAt;

    public FeatureStoreDTO() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public Long getSessionId() { return sessionId; }
    public void setSessionId(Long sessionId) { this.sessionId = sessionId; }

    public Long getBehaviorId() { return behaviorId; }
    public void setBehaviorId(Long behaviorId) { this.behaviorId = behaviorId; }

    public String getFeatureVersion() { return featureVersion; }
    public void setFeatureVersion(String featureVersion) { this.featureVersion = featureVersion; }

    public Map<String, Double> getFeatureVector() { return featureVector; }
    public void setFeatureVector(Map<String, Double> featureVector) { this.featureVector = featureVector; }

    public Double getQualityScore() { return qualityScore; }
    public void setQualityScore(Double qualityScore) { this.qualityScore = qualityScore; }

    public Integer getFeatureCount() { return featureCount; }
    public void setFeatureCount(Integer featureCount) { this.featureCount = featureCount; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}

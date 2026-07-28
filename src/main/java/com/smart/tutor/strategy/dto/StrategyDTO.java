package com.smart.tutor.strategy.dto;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Strategy DTO (Chapter 9D -- Strategy Selection Engine).
 *
 * The flattened, JSON-friendly shape {@code POST /api/v1/strategy/select}
 * (and the history/audit read endpoints, where applicable) returns --
 * built by {@link com.smart.tutor.strategy.StrategyMapper} from a {@link
 * com.smart.tutor.strategy.StrategyResult}, the same DTO Pattern split
 * Chapter 9C uses between {@code LearningDiagnosisResult} and {@code
 * LearningDiagnosisDTO}. Mutable plain class (Jackson-friendly, no
 * constructor-binding surprises) rather than a record, matching {@code
 * LearningDiagnosisDTO}'s own shape.
 *
 * Deliberately omits {@link com.smart.tutor.strategy.StrategyExplanation}
 * and the full {@link com.smart.tutor.strategy.StrategyRanking} --
 * those stay on {@code StrategyResult} for callers that read the Java
 * object directly (e.g. a future Chapter 9E); the DTO only carries what
 * the chapter brief's OUTPUT section lists in API-friendly, flattened
 * form (alternatives as strategy-name strings, not full evaluations).
 */
public class StrategyDTO {

    private String strategyId;
    private Long studentId;
    private Long sessionId;
    private String diagnosisId;

    private String selectedStrategy;
    private double rankingScore;
    private String selectionReason;

    private double confidenceOverall;
    private double diagnosisReliability;
    private double rankingMargin;

    private List<String> alternativeStrategies;

    private String headline;
    private List<String> highlights;

    private LocalDateTime timestamp;

    public StrategyDTO() {}

    public String getStrategyId() { return strategyId; }
    public void setStrategyId(String strategyId) { this.strategyId = strategyId; }

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }

    public Long getSessionId() { return sessionId; }
    public void setSessionId(Long sessionId) { this.sessionId = sessionId; }

    public String getDiagnosisId() { return diagnosisId; }
    public void setDiagnosisId(String diagnosisId) { this.diagnosisId = diagnosisId; }

    public String getSelectedStrategy() { return selectedStrategy; }
    public void setSelectedStrategy(String selectedStrategy) { this.selectedStrategy = selectedStrategy; }

    public double getRankingScore() { return rankingScore; }
    public void setRankingScore(double rankingScore) { this.rankingScore = rankingScore; }

    public String getSelectionReason() { return selectionReason; }
    public void setSelectionReason(String selectionReason) { this.selectionReason = selectionReason; }

    public double getConfidenceOverall() { return confidenceOverall; }
    public void setConfidenceOverall(double confidenceOverall) { this.confidenceOverall = confidenceOverall; }

    public double getDiagnosisReliability() { return diagnosisReliability; }
    public void setDiagnosisReliability(double diagnosisReliability) { this.diagnosisReliability = diagnosisReliability; }

    public double getRankingMargin() { return rankingMargin; }
    public void setRankingMargin(double rankingMargin) { this.rankingMargin = rankingMargin; }

    public List<String> getAlternativeStrategies() { return alternativeStrategies; }
    public void setAlternativeStrategies(List<String> alternativeStrategies) { this.alternativeStrategies = alternativeStrategies; }

    public String getHeadline() { return headline; }
    public void setHeadline(String headline) { this.headline = headline; }

    public List<String> getHighlights() { return highlights; }
    public void setHighlights(List<String> highlights) { this.highlights = highlights; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
}

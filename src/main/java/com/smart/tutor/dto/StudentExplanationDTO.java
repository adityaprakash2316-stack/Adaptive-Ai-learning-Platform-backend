package com.smart.tutor.dto;

import com.smart.tutor.model.ExplainabilityRecord;

import java.time.LocalDateTime;

/** Student-facing view of an ExplainabilityRecord -- same data teacher dashboards already read, just relabeled for a student audience. */
public class StudentExplanationDTO {
    private String agentName;
    private String whatItDecided;
    private String why;
    private Double confidence;
    private String outcome; // ACCEPTED, ACCEPTED_ON_RETRY, FALLBACK
    private LocalDateTime at;

    public static StudentExplanationDTO from(ExplainabilityRecord record) {
        StudentExplanationDTO dto = new StudentExplanationDTO();
        dto.agentName = friendlyAgentName(record.getAgentName());
        dto.whatItDecided = record.getDecisionSummary();
        dto.why = record.getReasoning();
        dto.confidence = record.getConfidence();
        dto.outcome = record.getOutcome() != null ? record.getOutcome().name() : null;
        dto.at = record.getCreatedAt();
        return dto;
    }

    private static String friendlyAgentName(String agentName) {
        if (agentName == null) return "The tutor";
        return switch (agentName) {
            case "HintGeneratorAgent" -> "Choosing your hint";
            case "VerificationAgent" -> "Checking your understanding";
            default -> agentName;
        };
    }

    public String getAgentName() { return agentName; }
    public void setAgentName(String agentName) { this.agentName = agentName; }

    public String getWhatItDecided() { return whatItDecided; }
    public void setWhatItDecided(String whatItDecided) { this.whatItDecided = whatItDecided; }

    public String getWhy() { return why; }
    public void setWhy(String why) { this.why = why; }

    public Double getConfidence() { return confidence; }
    public void setConfidence(Double confidence) { this.confidence = confidence; }

    public String getOutcome() { return outcome; }
    public void setOutcome(String outcome) { this.outcome = outcome; }

    public LocalDateTime getAt() { return at; }
    public void setAt(LocalDateTime at) { this.at = at; }
}
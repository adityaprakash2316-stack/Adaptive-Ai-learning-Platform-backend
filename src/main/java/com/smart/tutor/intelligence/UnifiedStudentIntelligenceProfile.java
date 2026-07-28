package com.smart.tutor.intelligence;

import com.smart.tutor.dto.StudentDashboardResponse;
import com.smart.tutor.knowledgegap.dto.KnowledgeGapDTO;
import com.smart.tutor.model.Achievement;
import com.smart.tutor.model.Intervention;
import com.smart.tutor.personalization.PersonalizationProfile;
import com.smart.tutor.reflection.dto.ReflectionDTO;
import com.smart.tutor.success.StudentRiskProfile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

public record UnifiedStudentIntelligenceProfile(
        Long studentId,
        StudentDashboardResponse academicPerformance,
        PersonalizationProfile personalization,
        ReflectionDTO reflection,
        KnowledgeGapDTO knowledgeGaps,
        StudentRiskProfile risk,
        List<Intervention> interventions,
        List<Achievement> achievements,
        UnifiedRecommendation recommendation,
        double confidenceScore,
        ExplainableIntelligence explanation,
        LocalDateTime generatedAt) {

    public UnifiedStudentIntelligenceProfile {
        Objects.requireNonNull(studentId, "studentId");
        Objects.requireNonNull(academicPerformance, "academicPerformance");
        Objects.requireNonNull(personalization, "personalization");
        Objects.requireNonNull(reflection, "reflection");
        Objects.requireNonNull(knowledgeGaps, "knowledgeGaps");
        Objects.requireNonNull(risk, "risk");
        interventions = interventions == null ? List.of() : List.copyOf(interventions);
        achievements = achievements == null ? List.of() : List.copyOf(achievements);
        Objects.requireNonNull(recommendation, "recommendation");
        confidenceScore = Math.max(0.0, Math.min(1.0, confidenceScore));
        Objects.requireNonNull(explanation, "explanation");
        Objects.requireNonNull(generatedAt, "generatedAt");
    }
}

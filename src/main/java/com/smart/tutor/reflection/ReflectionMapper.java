package com.smart.tutor.reflection;

import com.smart.tutor.reflection.dto.ReflectionDTO;
import org.springframework.stereotype.Component;

@Component
public class ReflectionMapper {

    public ReflectionDTO toDto(ReflectionReport report) {
        return new ReflectionDTO(
                report.reflectionId(),
                report.studentId(),
                report.reflectionScore().value(),
                report.reflectionScore().band(),
                report.decisionQuality().value(),
                report.recommendationEffectiveness().value(),
                report.difficultyEffectiveness().value(),
                report.learningPathEffectiveness().value(),
                report.goalAchievement().value(),
                report.learningEffectiveness().value(),
                report.strengths(),
                report.weaknesses(),
                report.improvementOpportunities(),
                report.reflectionConfidence().value(),
                report.reflectionConfidence().band(),
                report.insights(),
                report.reflectionSummary().headline(),
                report.reflectionSummary().highlights(),
                report.timestamp());
    }
}
